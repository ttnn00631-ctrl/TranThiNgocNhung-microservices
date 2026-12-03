package com.example.orderservice.dto;

import com.example.orderservice.entity.Cart;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(
        Long id,
        String customerName,
        String customerPhone,
        LocalDateTime createdAt,
        BigDecimal totalAmount,
        List<CartItemResponse> items
) {
    public static CartResponse from(Cart c) {
        return new CartResponse(c.getId(), c.getCustomerName(), c.getCustomerPhone(), c.getCreatedAt(),
                c.getTotalAmount(), c.getItems().stream().map(CartItemResponse::from).toList());
    }
}
