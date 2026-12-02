package com.example.orderservice.controller;

import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Các món (order_items) luôn nằm trong một đơn hàng cụ thể. */
@RestController
@RequestMapping("/api/orders/{orderId}/items")
public class OrderItemController {

    private final OrderService service;

    public OrderItemController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrderItem> getAll(@PathVariable Long orderId) {
        return service.getItems(orderId);
    }

    @GetMapping("/{itemId}")
    public OrderItem getById(@PathVariable Long orderId, @PathVariable Long itemId) {
        return service.getItem(orderId, itemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItem create(@PathVariable Long orderId, @Valid @RequestBody OrderItem item) {
        return service.addItem(orderId, item);
    }

    @PutMapping("/{itemId}")
    public OrderItem update(@PathVariable Long orderId, @PathVariable Long itemId,
                            @Valid @RequestBody OrderItem item) {
        return service.updateItem(orderId, itemId, item);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long orderId, @PathVariable Long itemId) {
        service.deleteItem(orderId, itemId);
    }
}
