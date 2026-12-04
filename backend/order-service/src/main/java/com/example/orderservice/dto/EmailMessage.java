package com.example.orderservice.dto;

/** Message dạng JSON gửi qua RabbitMQ (Câu C, mục 14). */
public record EmailMessage(Long orderId, String customerName, String email) {}
