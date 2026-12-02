package com.example.orderservice.service;

import com.example.orderservice.entity.*;
import com.example.orderservice.repository.CartItemRepository;
import com.example.orderservice.repository.CartRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository itemRepository;
    private final OrderRepository orderRepository;

    public CartService(CartRepository cartRepository, CartItemRepository itemRepository,
                       OrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
    }

    // ===================== CART =====================

    @Transactional(readOnly = true)
    public List<Cart> getAll() {
        return cartRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Cart getById(Long id) {
        return cartRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy giỏ hàng id = " + id));
    }

    public Cart create(Cart data) {
        Cart cart = new Cart();
        cart.setCustomerName(data.getCustomerName());
        cart.setCustomerPhone(data.getCustomerPhone());
        cart.setCreatedAt(LocalDateTime.now());
        return cartRepository.save(cart); // giỏ mới luôn rỗng, thêm món qua /items
    }

    public Cart update(Long id, Cart data) {
        Cart cart = getById(id);
        cart.setCustomerName(data.getCustomerName());
        cart.setCustomerPhone(data.getCustomerPhone());
        return cartRepository.save(cart);
    }

    public void delete(Long id) {
        cartRepository.delete(getById(id));
    }

    // ===================== CART ITEM =====================

    @Transactional(readOnly = true)
    public List<CartItem> getItems(Long cartId) {
        return getById(cartId).getItems();
    }

    @Transactional(readOnly = true)
    public CartItem getItem(Long cartId, Long itemId) {
        return itemRepository.findByIdAndCartId(itemId, cartId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy món id = " + itemId + " trong giỏ " + cartId));
    }

    /** Thêm món; nếu giỏ đã có cùng sản phẩm và cùng size thì cộng dồn số lượng. */
    public CartItem addItem(Long cartId, CartItem data) {
        Cart cart = getById(cartId);
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(data.getProductId())
                        && Objects.equals(i.getSize(), data.getSize()))
                .findFirst()
                .orElse(null);

        CartItem item;
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + data.getQuantity());
            existing.setUnitPrice(data.getUnitPrice());
            item = existing;
        } else {
            item = new CartItem();
            item.setCart(cart);
            item.setProductId(data.getProductId());
            item.setProductName(data.getProductName());
            item.setUnitPrice(data.getUnitPrice());
            item.setQuantity(data.getQuantity());
            item.setSize(data.getSize());
            item.setNote(data.getNote());
            cart.getItems().add(item);
        }
        cartRepository.flush(); // flush để cascade lưu món mới và có id
        return item;
    }

    public CartItem updateItem(Long cartId, Long itemId, CartItem data) {
        getById(cartId);
        CartItem item = getItem(cartId, itemId);
        item.setProductId(data.getProductId());
        item.setProductName(data.getProductName());
        item.setUnitPrice(data.getUnitPrice());
        item.setQuantity(data.getQuantity());
        item.setSize(data.getSize());
        item.setNote(data.getNote());
        cartRepository.flush();
        return item;
    }

    public void deleteItem(Long cartId, Long itemId) {
        Cart cart = getById(cartId);
        CartItem item = getItem(cartId, itemId);
        cart.getItems().remove(item); // orphanRemoval xóa dòng trong DB
        cartRepository.flush();
    }

    // ===================== CHECKOUT =====================

    /** Đặt hàng: chuyển toàn bộ món trong giỏ thành một đơn PENDING rồi làm rỗng giỏ. */
    public Order checkout(Long cartId, String note) {
        Cart cart = getById(cartId);
        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giỏ hàng đang trống");
        }

        Order order = new Order();
        order.setCustomerName(cart.getCustomerName());
        order.setCustomerPhone(cart.getCustomerPhone());
        order.setNote(note);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(ci.getProductId());
            oi.setProductName(ci.getProductName());
            oi.setUnitPrice(ci.getUnitPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setSize(ci.getSize());
            oi.setNote(ci.getNote());
            order.getItems().add(oi);
        }
        order.recalculateTotal();

        Order saved = orderRepository.save(order);
        cart.getItems().clear();
        return saved;
    }
}
