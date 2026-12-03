package com.example.orderservice.dto;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.entity.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String customerName,
        String customerPhone,
        OrderType orderType,
        String deliveryAddress,
        String note,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerName(), o.getCustomerPhone(), o.getOrderType(),
                o.getDeliveryAddress(), o.getNote(), o.getStatus(), o.getTotalAmount(), o.getCreatedAt(),
                o.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
