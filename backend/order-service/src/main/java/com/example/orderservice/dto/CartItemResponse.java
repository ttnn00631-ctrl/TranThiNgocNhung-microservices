package com.example.orderservice.dto;

import com.example.orderservice.entity.CartItem;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long menuItemId,
        String itemName,
        String sizeName,
        String toppings,
        String note,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {
    public static CartItemResponse from(CartItem i) {
        return new CartItemResponse(i.getId(), i.getMenuItemId(), i.getItemName(), i.getSizeName(),
                i.getToppings(), i.getNote(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal());
    }
}
