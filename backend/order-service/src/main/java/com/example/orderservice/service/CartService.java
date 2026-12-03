package com.example.orderservice.service;

import com.example.orderservice.dto.*;
import com.example.orderservice.entity.*;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.CartItemRepository;
import com.example.orderservice.repository.CartRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final MenuPricingService pricingService;

    public CartService(CartRepository cartRepository, CartItemRepository itemRepository,
                       OrderRepository orderRepository, MenuPricingService pricingService) {
        this.cartRepository = cartRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.pricingService = pricingService;
    }

    // ===================== CART =====================

    @Transactional(readOnly = true)
    public List<CartResponse> getAll() {
        return cartRepository.findAll().stream().map(CartResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CartResponse getById(Long id) {
        return CartResponse.from(findEntity(id));
    }

    public CartResponse create(CartRequest request) {
        Cart cart = new Cart();
        cart.setCustomerName(request.customerName().trim());
        cart.setCustomerPhone(blankToNull(request.customerPhone()));
        cart.setCreatedAt(LocalDateTime.now());
        return CartResponse.from(cartRepository.save(cart)); // giỏ mới luôn rỗng, thêm món qua /items
    }

    public CartResponse update(Long id, CartRequest request) {
        Cart cart = findEntity(id);
        cart.setCustomerName(request.customerName().trim());
        cart.setCustomerPhone(blankToNull(request.customerPhone()));
        return CartResponse.from(cartRepository.save(cart));
    }

    public void delete(Long id) {
        cartRepository.delete(findEntity(id));
    }

    // ===================== CART ITEM =====================

    @Transactional(readOnly = true)
    public List<CartItemResponse> getItems(Long cartId) {
        return findEntity(cartId).getItems().stream().map(CartItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CartItemResponse getItem(Long cartId, Long itemId) {
        return CartItemResponse.from(findItem(cartId, itemId));
    }

    /** Thêm đồ uống; nếu giỏ đã có đúng món (cùng size, topping, ghi chú) thì cộng dồn số lượng. */
    public CartItemResponse addItem(Long cartId, OrderItemRequest request) {
        Cart cart = findEntity(cartId);
        MenuPricingService.PricedLine line = pricingService.price(request);

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getMenuItemId().equals(line.menuItemId())
                        && Objects.equals(i.getSizeName(), line.sizeName())
                        && Objects.equals(i.getToppings(), line.toppings())
                        && Objects.equals(i.getNote(), blankToNull(line.note())))
                .findFirst()
                .orElse(null);

        CartItem item;
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + line.quantity());
            existing.setUnitPrice(line.unitPrice());
            item = existing;
        } else {
            item = new CartItem();
            item.setCart(cart);
            copyLine(item, line);
            cart.getItems().add(item);
        }
        cartRepository.flush(); // flush để cascade lưu món mới và có id
        return CartItemResponse.from(item);
    }

    public CartItemResponse updateItem(Long cartId, Long itemId, OrderItemRequest request) {
        findEntity(cartId);
        CartItem item = findItem(cartId, itemId);
        copyLine(item, pricingService.price(request));
        cartRepository.flush();
        return CartItemResponse.from(item);
    }

    public void deleteItem(Long cartId, Long itemId) {
        Cart cart = findEntity(cartId);
        CartItem item = findItem(cartId, itemId);
        cart.getItems().remove(item); // orphanRemoval xóa dòng trong DB
        cartRepository.flush();
    }

    // ===================== CHECKOUT =====================

    /** Đặt hàng: chuyển toàn bộ món trong giỏ thành một đơn PENDING rồi làm rỗng giỏ. */
    public OrderResponse checkout(Long cartId, CheckoutRequest request) {
        Cart cart = findEntity(cartId);
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Giỏ hàng đang trống");
        }
        if (request.orderType() == OrderType.DELIVERY
                && (request.deliveryAddress() == null || request.deliveryAddress().isBlank())) {
            throw new BadRequestException("Vui lòng nhập địa chỉ giao hàng");
        }

        Order order = new Order();
        order.setCustomerName(cart.getCustomerName());
        order.setCustomerPhone(cart.getCustomerPhone());
        order.setOrderType(request.orderType());
        order.setDeliveryAddress(blankToNull(request.deliveryAddress()));
        order.setNote(blankToNull(request.note()));
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setMenuItemId(ci.getMenuItemId());
            oi.setItemName(ci.getItemName());
            oi.setUnitPrice(ci.getUnitPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setSizeName(ci.getSizeName());
            oi.setToppings(ci.getToppings());
            oi.setNote(ci.getNote());
            order.getItems().add(oi);
        }
        order.recalculateTotal();

        Order saved = orderRepository.save(order);
        cart.getItems().clear();
        return OrderResponse.from(saved);
    }

    // ===================== helper =====================

    private Cart findEntity(Long id) {
        return cartRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy giỏ hàng id = " + id));
    }

    private CartItem findItem(Long cartId, Long itemId) {
        return itemRepository.findByIdAndCartId(itemId, cartId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy đồ uống id = " + itemId + " trong giỏ " + cartId));
    }

    private void copyLine(CartItem item, MenuPricingService.PricedLine line) {
        item.setMenuItemId(line.menuItemId());
        item.setItemName(line.itemName());
        item.setUnitPrice(line.unitPrice());
        item.setQuantity(line.quantity());
        item.setSizeName(line.sizeName());
        item.setToppings(line.toppings());
        item.setNote(blankToNull(line.note()));
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
