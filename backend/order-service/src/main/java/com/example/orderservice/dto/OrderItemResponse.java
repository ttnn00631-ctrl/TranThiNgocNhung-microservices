package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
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
    public static OrderItemResponse from(OrderItem i) {
        return new OrderItemResponse(i.getId(), i.getMenuItemId(), i.getItemName(), i.getSizeName(),
                i.getToppings(), i.getNote(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal());
    }
}
