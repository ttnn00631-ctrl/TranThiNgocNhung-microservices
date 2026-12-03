package com.example.orderservice.controller;

import com.example.orderservice.dto.CartItemResponse;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carts/{cartId}/items")
public class CartItemController {

    private final CartService service;

    public CartItemController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public List<CartItemResponse> getAll(@PathVariable Long cartId) {
        return service.getItems(cartId);
    }

    @GetMapping("/{itemId}")
    public CartItemResponse getById(@PathVariable Long cartId, @PathVariable Long itemId) {
        return service.getItem(cartId, itemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartItemResponse create(@PathVariable Long cartId, @Valid @RequestBody OrderItemRequest request) {
        return service.addItem(cartId, request);
    }

    @PutMapping("/{itemId}")
    public CartItemResponse update(@PathVariable Long cartId, @PathVariable Long itemId,
                                   @Valid @RequestBody OrderItemRequest request) {
        return service.updateItem(cartId, itemId, request);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long cartId, @PathVariable Long itemId) {
        service.deleteItem(cartId, itemId);
    }
}
