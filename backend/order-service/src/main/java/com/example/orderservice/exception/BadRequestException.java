package com.example.orderservice.exception;

/** Dữ liệu gửi lên sai nghiệp vụ (vd: đồ uống tạm hết) -> HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
