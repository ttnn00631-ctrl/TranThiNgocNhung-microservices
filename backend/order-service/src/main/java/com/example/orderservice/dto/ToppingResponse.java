package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Topping nhận từ Menu Service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ToppingResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean available
) {}
