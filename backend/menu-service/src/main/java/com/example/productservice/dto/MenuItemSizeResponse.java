package com.example.menuservice.dto;

import com.example.menuservice.entity.MenuItemSize;

import java.math.BigDecimal;

public record MenuItemSizeResponse(
        Long id,
        Long menuItemId,
        String sizeName,
        BigDecimal extraPrice
) {
    public static MenuItemSizeResponse from(MenuItemSize s) {
        return new MenuItemSizeResponse(s.getId(), s.getMenuItem().getId(), s.getSizeName(), s.getExtraPrice());
    }
}
