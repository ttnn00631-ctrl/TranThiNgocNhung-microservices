package com.example.menuservice.dto;

import com.example.menuservice.entity.MenuItem;

import java.math.BigDecimal;
import java.util.List;

public record MenuItemResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        boolean available,
        int soldCount,
        Long categoryId,
        String categoryName,
        List<MenuItemSizeResponse> sizes
) {
    public static MenuItemResponse from(MenuItem m, List<MenuItemSizeResponse> sizes) {
        return new MenuItemResponse(
                m.getId(), m.getName(), m.getDescription(), m.getPrice(), m.getImageUrl(),
                m.isAvailable(), m.getSoldCount(), m.getCategory().getId(), m.getCategory().getName(), sizes);
    }
}
