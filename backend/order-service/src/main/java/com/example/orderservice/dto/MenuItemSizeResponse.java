package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Size của đồ uống, nhận từ Menu Service (chỉ lấy các thuộc tính cần dùng). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItemSizeResponse(
        Long id,
        String sizeName,
        BigDecimal extraPrice
) {}
