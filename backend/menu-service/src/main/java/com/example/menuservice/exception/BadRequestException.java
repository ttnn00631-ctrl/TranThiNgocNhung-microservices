package com.example.menuservice.exception;

/** Dữ liệu gửi lên sai nghiệp vụ -> HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
