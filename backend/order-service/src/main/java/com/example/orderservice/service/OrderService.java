package com.example.orderservice.service;

import com.example.orderservice.dto.*;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.entity.OrderType;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.ConflictException;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final MenuPricingService pricingService;

    public OrderService(OrderRepository orderRepository, OrderItemRepository itemRepository,
                        MenuPricingService pricingService) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.pricingService = pricingService;
    }

    // ===================== Kiểm tra giao tiếp với Menu Service =====================

    public MenuItemResponse getMenuItem(Long menuItemId) {
        return pricingService.getMenuItem(menuItemId);
    }

    // ===================== Quy trình đặt hàng liên Microservice =====================

    /**
     * Tạo đơn hàng:
     * 1. Với từng đồ uống: gọi Menu Service kiểm tra còn bán, lấy giá (size, topping)
     * 2. Tính thành tiền từng dòng và tổng tiền
     * 3. Lưu đơn ở trạng thái PENDING (kèm tên và đơn giá tại thời điểm đặt)
     * 4. Trả về OrderResponse
     */
    public OrderResponse createOrder(OrderRequest request) {
        checkDeliveryAddress(request.orderType(), request.deliveryAddress());

        Order order = new Order();
        order.setCustomerName(request.customerName().trim());
        order.setCustomerPhone(blankToNull(request.customerPhone()));
        order.setOrderType(request.orderType());
        order.setDeliveryAddress(blankToNull(request.deliveryAddress()));
        order.setNote(blankToNull(request.note()));
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        for (OrderItemRequest itemRequest : request.items()) {
            order.getItems().add(buildItem(order, itemRequest));
        }
        order.recalculateTotal();

        return OrderResponse.from(orderRepository.save(order));
    }

    // ===================== CRUD đơn hàng =====================

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll(OrderStatus status) {
        List<Order> orders = status != null
                ? orderRepository.findByStatusOrderByCreatedAtDesc(status)
                : orderRepository.findAllByOrderByCreatedAtDesc();
        return orders.stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return OrderResponse.from(findEntity(id));
    }

    public OrderResponse update(Long id, OrderUpdateRequest request) {
        Order order = findEntity(id);
        ensureEditable(order);
        checkDeliveryAddress(request.orderType(), request.deliveryAddress());
        order.setCustomerName(request.customerName().trim());
        order.setCustomerPhone(blankToNull(request.customerPhone()));
        order.setOrderType(request.orderType());
        order.setDeliveryAddress(blankToNull(request.deliveryAddress()));
        order.setNote(blankToNull(request.note()));
        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse updateStatus(Long id, OrderStatus next) {
        Order order = findEntity(id);
        if (!order.getStatus().canChangeTo(next)) {
            throw new ConflictException("Không thể chuyển đơn từ " + order.getStatus() + " sang " + next);
        }
        order.setStatus(next);
        return OrderResponse.from(orderRepository.save(order));
    }

    public void delete(Long id) {
        Order order = findEntity(id);
        ensureEditable(order);
        orderRepository.delete(order);
    }

    // ===================== CRUD món trong đơn =====================

    @Transactional(readOnly = true)
    public List<OrderItemResponse> getItems(Long orderId) {
        return findEntity(orderId).getItems().stream().map(OrderItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponse getItem(Long orderId, Long itemId) {
        return OrderItemResponse.from(findItem(orderId, itemId));
    }

    public OrderItemResponse addItem(Long orderId, OrderItemRequest request) {
        Order order = findEntity(orderId);
        ensureEditable(order);
        OrderItem item = buildItem(order, request);
        order.getItems().add(item);
        order.recalculateTotal();
        orderRepository.flush(); // flush để cascade lưu món mới và có id
        return OrderItemResponse.from(item);
    }

    public OrderItemResponse updateItem(Long orderId, Long itemId, OrderItemRequest request) {
        Order order = findEntity(orderId);
        ensureEditable(order);
        OrderItem item = findItem(orderId, itemId);
        MenuPricingService.PricedLine line = pricingService.price(request);
        copyLine(item, line);
        order.recalculateTotal();
        orderRepository.flush();
        return OrderItemResponse.from(item);
    }

    public void deleteItem(Long orderId, Long itemId) {
        Order order = findEntity(orderId);
        ensureEditable(order);
        OrderItem item = findItem(orderId, itemId);
        if (order.getItems().size() == 1) {
            throw new ConflictException("Đơn phải còn ít nhất 1 đồ uống; hãy hủy hoặc xóa cả đơn");
        }
        order.getItems().remove(item); // orphanRemoval xóa dòng trong DB
        order.recalculateTotal();
        orderRepository.flush();
    }

    // ===================== helper =====================

    private Order findEntity(Long id) {
        return orderRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy đơn hàng id = " + id));
    }

    private OrderItem findItem(Long orderId, Long itemId) {
        return itemRepository.findByIdAndOrderId(itemId, orderId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy đồ uống id = " + itemId + " trong đơn " + orderId));
    }

    private OrderItem buildItem(Order order, OrderItemRequest request) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        copyLine(item, pricingService.price(request));
        return item;
    }

    private void copyLine(OrderItem item, MenuPricingService.PricedLine line) {
        item.setMenuItemId(line.menuItemId());
        item.setItemName(line.itemName());
        item.setUnitPrice(line.unitPrice());
        item.setQuantity(line.quantity());
        item.setSizeName(line.sizeName());
        item.setToppings(line.toppings());
        item.setNote(blankToNull(line.note()));
    }

    private void ensureEditable(Order order) {
        if (!order.getStatus().isEditable()) {
            throw new ConflictException("Đơn đang ở trạng thái " + order.getStatus() + ", không thể chỉnh sửa");
        }
    }

    private void checkDeliveryAddress(OrderType type, String address) {
        if (type == OrderType.DELIVERY && (address == null || address.isBlank())) {
            throw new BadRequestException("Vui lòng nhập địa chỉ giao hàng");
        }
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
