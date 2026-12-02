package com.example.productservice.repository;

import com.example.productservice.entity.ProductSize;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductSizeRepository extends JpaRepository<ProductSize, Long> {

    List<ProductSize> findByProductId(Long productId);

    Optional<ProductSize> findByIdAndProductId(Long id, Long productId);

    void deleteByProductId(Long productId);
}
