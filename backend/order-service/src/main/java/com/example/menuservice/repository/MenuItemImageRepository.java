package com.example.menuservice.repository;

import com.example.menuservice.entity.MenuItemImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemImageRepository extends JpaRepository<MenuItemImage, Long> {

    List<MenuItemImage> findByMenuItemId(Long menuItemId);

    Optional<MenuItemImage> findByIdAndMenuItemId(Long id, Long menuItemId);

    void deleteByMenuItemId(Long menuItemId);
}
