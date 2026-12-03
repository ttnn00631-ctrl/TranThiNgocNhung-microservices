package com.example.orderservice.exception;

/** Thao tác không hợp lệ với trạng thái hiện tại (vd: sửa đơn đã hoàn thành) -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
