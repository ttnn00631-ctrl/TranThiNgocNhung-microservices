package com.example.menuservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MenuItemRequest(
        @NotBlank(message = "Tên đồ uống không được để trống")
        @Size(max = 150, message = "Tên đồ uống tối đa 150 ký tự")
        String name,

        @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
        String description,

        @NotNull(message = "Giá bán không được để trống")
        @Positive(message = "Giá bán phải lớn hơn 0")
        @Digits(integer = 8, fraction = 2, message = "Giá bán không hợp lệ")
        BigDecimal price,

        @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự")
        String imageUrl,

        // null = mặc định đang bán
        Boolean available,

        @NotNull(message = "Loại đồ uống không được để trống")
        @Positive(message = "Loại đồ uống không hợp lệ")
        Long categoryId
) {}
