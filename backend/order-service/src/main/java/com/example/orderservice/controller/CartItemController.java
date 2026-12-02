package com.example.orderservice.controller;

import com.example.orderservice.entity.CartItem;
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
    public List<CartItem> getAll(@PathVariable Long cartId) {
        return service.getItems(cartId);
    }

    @GetMapping("/{itemId}")
    public CartItem getById(@PathVariable Long cartId, @PathVariable Long itemId) {
        return service.getItem(cartId, itemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartItem create(@PathVariable Long cartId, @Valid @RequestBody CartItem item) {
        return service.addItem(cartId, item);
    }

    @PutMapping("/{itemId}")
    public CartItem update(@PathVariable Long cartId, @PathVariable Long itemId,
                           @Valid @RequestBody CartItem item) {
        return service.updateItem(cartId, itemId, item);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long cartId, @PathVariable Long itemId) {
        service.deleteItem(cartId, itemId);
    }
}
