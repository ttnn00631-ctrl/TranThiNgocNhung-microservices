package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderType;
import jakarta.validation.constraints.*;

/** Cập nhật thông tin chung của đơn (không gồm danh sách món và trạng thái). */
public record OrderUpdateRequest(
        @NotBlank(message = "Tên khách hàng không được để trống")
        @Size(max = 100, message = "Tên khách hàng tối đa 100 ký tự")
        String customerName,

        @Pattern(regexp = "^$|^(\\+84|0)\\d{9,10}$", message = "Số điện thoại không hợp lệ")
        String customerPhone,

        @NotNull(message = "Vui lòng chọn hình thức nhận đồ uống")
        OrderType orderType,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String deliveryAddress,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
