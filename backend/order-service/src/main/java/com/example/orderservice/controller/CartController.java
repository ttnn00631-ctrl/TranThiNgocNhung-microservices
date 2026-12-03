package com.example.orderservice.controller;

import com.example.orderservice.dto.CartRequest;
import com.example.orderservice.dto.CartResponse;
import com.example.orderservice.dto.CheckoutRequest;
import com.example.orderservice.dto.OrderResponse;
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
    public List<CartResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CartResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse create(@Valid @RequestBody CartRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CartResponse update(@PathVariable Long id, @Valid @RequestBody CartRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // POST /api/carts/{id}/checkout   body: {"orderType": "TAKE_AWAY", "note": "..."}
    @PostMapping("/{id}/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@PathVariable Long id, @Valid @RequestBody CheckoutRequest request) {
        return service.checkout(id, request);
    }
}
