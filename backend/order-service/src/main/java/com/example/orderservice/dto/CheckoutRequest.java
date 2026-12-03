package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Đặt hàng từ giỏ hàng đã lưu trên server. */
public record CheckoutRequest(
        @NotNull(message = "Vui lòng chọn hình thức nhận đồ uống")
        OrderType orderType,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String deliveryAddress,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
