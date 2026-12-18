package com.example.menuservice.repository;

import com.example.menuservice.entity.ProcessedOrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedOrderEventRepository extends JpaRepository<ProcessedOrderEvent, Long> {
    boolean existsByOrderId(Long orderId);
}
