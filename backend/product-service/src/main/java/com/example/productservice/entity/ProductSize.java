package com.example.productservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Size của một sản phẩm (S/M/L) và số tiền cộng thêm so với giá gốc. */
@Entity
@Table(name = "product_sizes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "size_name"}))
public class ProductSize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotBlank(message = "Tên size không được để trống")
    @Column(name = "size_name", nullable = false, length = 20)
    private String sizeName;

    @NotNull(message = "Giá cộng thêm không được để trống")
    @PositiveOrZero(message = "Giá cộng thêm không được âm")
    @Column(name = "extra_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraPrice;

    public ProductSize() {
    }

    public Long getProductId() {
        return product != null ? product.getId() : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getSizeName() { return sizeName; }
    public void setSizeName(String sizeName) { this.sizeName = sizeName; }

    public BigDecimal getExtraPrice() { return extraPrice; }
    public void setExtraPrice(BigDecimal extraPrice) { this.extraPrice = extraPrice; }
}
