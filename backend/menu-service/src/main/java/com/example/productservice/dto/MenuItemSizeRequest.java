package com.example.menuservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MenuItemSizeRequest(
        @NotBlank(message = "Tên size không được để trống")
        @Size(max = 20, message = "Tên size tối đa 20 ký tự")
        String sizeName,

        @NotNull(message = "Giá cộng thêm không được để trống")
        @PositiveOrZero(message = "Giá cộng thêm không được âm")
        @Digits(integer = 8, fraction = 2, message = "Giá cộng thêm không hợp lệ")
        BigDecimal extraPrice
) {}
