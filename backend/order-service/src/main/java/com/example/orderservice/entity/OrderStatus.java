package com.example.orderservice.entity;

public enum OrderStatus {
    PENDING,     // Chờ xác nhận
    CONFIRMED,   // Đã xác nhận
    PREPARING,   // Đang pha chế
    READY,       // Sẵn sàng giao / nhận
    COMPLETED,   // Hoàn thành
    CANCELLED;   // Đã hủy

    /** Luồng trạng thái hợp lệ: PENDING -> CONFIRMED -> PREPARING -> READY -> COMPLETED. */
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case PENDING -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == PREPARING || next == CANCELLED;
            case PREPARING -> next == READY;
            case READY -> next == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    /** Chỉ được sửa thông tin đơn khi chưa vào pha chế. */
    public boolean isEditable() {
        return this == PENDING || this == CONFIRMED;
    }
}
