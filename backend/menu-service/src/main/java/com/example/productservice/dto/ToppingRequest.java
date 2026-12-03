package com.example.menuservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ToppingRequest(
        @NotBlank(message = "Tên topping không được để trống")
        @Size(max = 100, message = "Tên topping tối đa 100 ký tự")
        String name,

        @NotNull(message = "Giá topping không được để trống")
        @PositiveOrZero(message = "Giá topping không được âm")
        @Digits(integer = 8, fraction = 2, message = "Giá topping không hợp lệ")
        BigDecimal price,

        // null = mặc định đang bán
        Boolean available
) {}
