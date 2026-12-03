package com.example.menuservice.repository;

import com.example.menuservice.entity.MenuItemSize;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MenuItemSizeRepository extends JpaRepository<MenuItemSize, Long> {

    List<MenuItemSize> findByMenuItemId(Long menuItemId);

    List<MenuItemSize> findByMenuItemIdIn(Collection<Long> menuItemIds);

    Optional<MenuItemSize> findByIdAndMenuItemId(Long id, Long menuItemId);

    boolean existsByMenuItemIdAndSizeNameIgnoreCase(Long menuItemId, String sizeName);

    boolean existsByMenuItemIdAndSizeNameIgnoreCaseAndIdNot(Long menuItemId, String sizeName, Long id);

    void deleteByMenuItemId(Long menuItemId);
}
