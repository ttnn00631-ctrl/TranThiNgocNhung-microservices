package com.example.productservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "product_images")
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore // JSON chỉ trả productId (xem getProductId) để tránh lồng object
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotBlank(message = "Đường dẫn ảnh không được để trống")
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    // true = ảnh đại diện của sản phẩm (mỗi sản phẩm chỉ có 1 ảnh đại diện)
    @Column(name = "is_primary", nullable = false)
    private boolean primaryImage = false;

    public ProductImage() {
    }

    public Long getProductId() {
        return product != null ? product.getId() : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isPrimaryImage() { return primaryImage; }
    public void setPrimaryImage(boolean primaryImage) { this.primaryImage = primaryImage; }
}
