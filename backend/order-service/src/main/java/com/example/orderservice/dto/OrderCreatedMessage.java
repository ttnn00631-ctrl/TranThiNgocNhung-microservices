package com.example.orderservice.dto;

import java.util.List;

public record OrderCreatedMessage(
        Long orderId,
        String customerName,
        List<Item> items
) {
    public record Item(Long menuItemId, Integer quantity) {}
}