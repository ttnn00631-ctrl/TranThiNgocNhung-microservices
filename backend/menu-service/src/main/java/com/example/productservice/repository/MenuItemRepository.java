package com.example.menuservice.repository;

import com.example.menuservice.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByCategoryId(Long categoryId);

    List<MenuItem> findByNameContainingIgnoreCase(String keyword);

    List<MenuItem> findByCategoryIdAndNameContainingIgnoreCase(Long categoryId, String keyword);

    long countByCategoryId(Long categoryId);
}
