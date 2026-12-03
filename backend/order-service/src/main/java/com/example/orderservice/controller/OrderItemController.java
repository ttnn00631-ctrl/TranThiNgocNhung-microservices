package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Các dòng đồ uống (order_items) luôn nằm trong một đơn hàng cụ thể. */
@RestController
@RequestMapping("/api/orders/{orderId}/items")
public class OrderItemController {

    private final OrderService service;

    public OrderItemController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrderItemResponse> getAll(@PathVariable Long orderId) {
        return service.getItems(orderId);
    }

    @GetMapping("/{itemId}")
    public OrderItemResponse getById(@PathVariable Long orderId, @PathVariable Long itemId) {
        return service.getItem(orderId, itemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItemResponse create(@PathVariable Long orderId, @Valid @RequestBody OrderItemRequest request) {
        return service.addItem(orderId, request);
    }

    @PutMapping("/{itemId}")
    public OrderItemResponse update(@PathVariable Long orderId, @PathVariable Long itemId,
                                    @Valid @RequestBody OrderItemRequest request) {
        return service.updateItem(orderId, itemId, request);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long orderId, @PathVariable Long itemId) {
        service.deleteItem(orderId, itemId);
    }
}
