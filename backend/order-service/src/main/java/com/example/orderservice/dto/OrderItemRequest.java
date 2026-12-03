package com.example.orderservice.dto;

import jakarta.validation.constraints.*;

import java.util.List;

/** Một dòng đồ uống trong đơn hàng / giỏ hàng. Giá do server lấy từ Menu Service. */
public record OrderItemRequest(
        @NotNull(message = "Mã đồ uống không được để trống")
        @Positive(message = "Mã đồ uống không hợp lệ")
        Long menuItemId,

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải lớn hơn 0")
        @Max(value = 50, message = "Số lượng tối đa 50 ly")
        Integer quantity,

        @Size(max = 20, message = "Tên size tối đa 20 ký tự")
        String sizeName,

        List<@NotNull(message = "Mã topping không được để trống")
             @Positive(message = "Mã topping không hợp lệ") Long> toppingIds,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
