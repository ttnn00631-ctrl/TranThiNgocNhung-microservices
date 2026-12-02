package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository itemRepository) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    // ===================== ORDER =====================

    @Transactional(readOnly = true)
    public List<Order> getAll(OrderStatus status) {
        if (status != null) {
            return orderRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy đơn hàng id = " + id));
    }

    public Order create(Order data) {
        Order order = new Order();
        order.setCustomerName(data.getCustomerName());
        order.setCustomerPhone(data.getCustomerPhone());
        order.setNote(data.getNote());
        order.setStatus(OrderStatus.PENDING); // đơn mới luôn bắt đầu ở PENDING
        order.setCreatedAt(LocalDateTime.now());
        replaceItems(order, data.getItems());
        return orderRepository.save(order);
    }

    public Order update(Long id, Order data) {
        Order order = getById(id);
        ensureEditable(order);
        order.setCustomerName(data.getCustomerName());
        order.setCustomerPhone(data.getCustomerPhone());
        order.setNote(data.getNote());
        // Trạng thái chỉ đổi qua PATCH /api/orders/{id}/status
        replaceItems(order, data.getItems());
        return orderRepository.save(order);
    }

    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getById(id);
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn đã " + order.getStatus() + ", không thể đổi trạng thái");
        }
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void delete(Long id) {
        orderRepository.delete(getById(id));
    }

    // ===================== ORDER ITEM =====================

    @Transactional(readOnly = true)
    public List<OrderItem> getItems(Long orderId) {
        return getById(orderId).getItems();
    }

    @Transactional(readOnly = true)
    public OrderItem getItem(Long orderId, Long itemId) {
        return itemRepository.findByIdAndOrderId(itemId, orderId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy món id = " + itemId + " trong đơn " + orderId));
    }

    public OrderItem addItem(Long orderId, OrderItem data) {
        Order order = getById(orderId);
        ensureEditable(order);
        OrderItem item = copyItem(data);
        item.setOrder(order);
        order.getItems().add(item);
        order.recalculateTotal();
        orderRepository.flush(); // order đang được quản lý: flush để cascade lưu món và có id
        return item;
    }

    public OrderItem updateItem(Long orderId, Long itemId, OrderItem data) {
        Order order = getById(orderId);
        ensureEditable(order);
        OrderItem item = getItem(orderId, itemId);
        item.setProductId(data.getProductId());
        item.setProductName(data.getProductName());
        item.setUnitPrice(data.getUnitPrice());
        item.setQuantity(data.getQuantity());
        item.setSize(data.getSize());
        item.setNote(data.getNote());
        order.recalculateTotal();
        orderRepository.flush(); // order đang được quản lý: flush để cascade lưu món và có id
        return item;
    }

    public void deleteItem(Long orderId, Long itemId) {
        Order order = getById(orderId);
        ensureEditable(order);
        OrderItem item = getItem(orderId, itemId);
        if (order.getItems().size() == 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn phải còn ít nhất 1 món; hãy xóa cả đơn hoặc hủy đơn");
        }
        order.getItems().remove(item); // orphanRemoval sẽ xóa dòng trong DB
        order.recalculateTotal();
        orderRepository.flush(); // order đang được quản lý: flush để cascade lưu món và có id
    }

    // ===================== helper =====================

    private void replaceItems(Order order, List<OrderItem> newItems) {
        order.getItems().clear();
        List<OrderItem> copies = new ArrayList<>();
        for (OrderItem data : newItems) {
            OrderItem item = copyItem(data);
            item.setOrder(order);
            copies.add(item);
        }
        order.getItems().addAll(copies);
        order.recalculateTotal();
    }

    private OrderItem copyItem(OrderItem data) {
        OrderItem item = new OrderItem();
        item.setProductId(data.getProductId());
        item.setProductName(data.getProductName());
        item.setUnitPrice(data.getUnitPrice());
        item.setQuantity(data.getQuantity());
        item.setSize(data.getSize());
        item.setNote(data.getNote());
        return item;
    }

    private void ensureEditable(Order order) {
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn đã " + order.getStatus() + ", không thể chỉnh sửa");
        }
    }
}
