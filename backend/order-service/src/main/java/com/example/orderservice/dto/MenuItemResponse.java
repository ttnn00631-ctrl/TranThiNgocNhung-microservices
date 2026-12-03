package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/** Đồ uống nhận từ Menu Service (chỉ lấy các thuộc tính cần cho nghiệp vụ đặt hàng). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean available,
        List<MenuItemSizeResponse> sizes
) {}
