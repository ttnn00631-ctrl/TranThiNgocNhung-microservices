package com.example.menuservice.exception;

/** Trùng dữ liệu hoặc xung đột ràng buộc -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
