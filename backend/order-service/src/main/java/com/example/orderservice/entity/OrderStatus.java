package com.example.orderservice.entity;

public enum OrderStatus {
    PENDING,     // Chờ xác nhận
    PREPARING,   // Đang pha chế
    COMPLETED,   // Hoàn thành
    CANCELLED    // Đã hủy
}
