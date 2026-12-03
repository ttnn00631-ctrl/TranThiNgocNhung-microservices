package com.example.menuservice.dto;

import com.example.menuservice.entity.Topping;

import java.math.BigDecimal;

public record ToppingResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean available
) {
    public static ToppingResponse from(Topping t) {
        return new ToppingResponse(t.getId(), t.getName(), t.getPrice(), t.isAvailable());
    }
}
