package com.example.orderservice.controller;

import com.example.orderservice.dto.*;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.messaging.OrderEventProducer;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;
    private final OrderEventProducer orderEventProducer;


    public OrderController(OrderService service, OrderEventProducer orderEventProducer) {
    this.service = service;
    this.orderEventProducer = orderEventProducer;
}

    // GET /api/orders/menu-items/1  -> kiểm tra giao tiếp Order Service -> Menu Service
    @GetMapping("/menu-items/{id}")
    public MenuItemResponse getMenuItem(@PathVariable Long id) {
        return service.getMenuItem(id);
    }

    // GET /api/orders?status=PENDING
    @GetMapping
    public List<OrderResponse> getAll(@RequestParam(required = false) OrderStatus status) {
        return service.getAll(status);
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // Quy trình đặt hàng liên Microservice (201 Created)
  @PostMapping
public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
    OrderResponse order = service.createOrder(request);   // RestClient -> Menu + lưu đơn (đồng bộ)
    orderEventProducer.sendOrderCreated(order);           // RabbitMQ (bất đồng bộ)
    return ResponseEntity.status(HttpStatus.CREATED).body(order);
}

    @PutMapping("/{id}")
    public OrderResponse update(@PathVariable Long id, @Valid @RequestBody OrderUpdateRequest request) {
        return service.update(id, request);
    }

    // PATCH /api/orders/{id}/status   body: {"status": "CONFIRMED"}
    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
