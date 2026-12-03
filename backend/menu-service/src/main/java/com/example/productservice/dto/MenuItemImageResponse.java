package com.example.menuservice.dto;

import com.example.menuservice.entity.MenuItemImage;

public record MenuItemImageResponse(
        Long id,
        Long menuItemId,
        String imageUrl,
        boolean primaryImage
) {
    public static MenuItemImageResponse from(MenuItemImage i) {
        return new MenuItemImageResponse(i.getId(), i.getMenuItem().getId(), i.getImageUrl(), i.isPrimaryImage());
    }
}
