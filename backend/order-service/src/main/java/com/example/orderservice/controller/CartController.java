package com.example.orderservice.controller;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.entity.Order;
import com.example.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public List<Cart> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Cart getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cart create(@Valid @RequestBody Cart cart) {
        return service.create(cart);
    }

    @PutMapping("/{id}")
    public Cart update(@PathVariable Long id, @Valid @RequestBody Cart cart) {
        return service.update(id, cart);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // POST /api/carts/{id}/checkout   body (tùy chọn): {"note": "Ít đá"}
    @PostMapping("/{id}/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(@PathVariable Long id, @RequestBody(required = false) CheckoutRequest request) {
        return service.checkout(id, request != null ? request.note() : null);
    }

    public record CheckoutRequest(String note) {
    }
}
