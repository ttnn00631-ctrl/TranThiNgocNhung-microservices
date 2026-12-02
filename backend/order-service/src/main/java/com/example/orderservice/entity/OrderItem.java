package com.example.orderservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore // tránh vòng lặp vô hạn Order <-> OrderItem khi trả JSON
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Chỉ lưu id sản phẩm của product-service (không có khóa ngoại sang DB khác)
    @NotNull(message = "productId không được để trống")
    @Column(name = "product_id", nullable = false)
    private Long productId;

    // Lưu lại tên và giá tại thời điểm đặt, để đơn cũ không đổi khi menu đổi giá
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @NotNull(message = "Đơn giá không được để trống")
    @PositiveOrZero(message = "Đơn giá không được âm")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Min(value = 1, message = "Số lượng phải từ 1 trở lên")
    @Column(nullable = false)
    private int quantity;

    @Column(name = "size_name", length = 20)
    private String size;

    // Ví dụ: "50% đường, ít đá, thêm trân châu"
    @Column(length = 255)
    private String note;

    public OrderItem() {
    }

    public BigDecimal getSubtotal() {
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
