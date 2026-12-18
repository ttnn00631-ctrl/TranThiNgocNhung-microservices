package com.example.menuservice.repository;

import com.example.menuservice.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByCategoryIdAndDeletedFalse(Long categoryId);

    List<MenuItem> findByNameContainingIgnoreCaseAndDeletedFalse(String keyword);

    List<MenuItem> findByCategoryIdAndNameContainingIgnoreCaseAndDeletedFalse(Long categoryId, String keyword);

    List<MenuItem> findByDeletedTrue();

    List<MenuItem> findByDeletedFalse();

    long countByCategoryId(Long categoryId);

    @Modifying
    @Query("update MenuItem m set m.soldCount = m.soldCount + :quantity where m.id = :id")
    int increaseSoldCount(@Param("id") Long id, @Param("quantity") int quantity);
}
