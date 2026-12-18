package com.example.menuservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Một món (đồ uống) trong thực đơn. */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    // Giá gốc (size nhỏ nhất); giá cộng thêm của từng size nằm ở MenuItemSize
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // true = đang bán, false = tạm hết
    @Column(nullable = false)
    private boolean available = true;
    @Column(name = "sold_count", nullable = false, columnDefinition = "int not null default 0")
    private int soldCount = 0;
    @Column(nullable = false)
    private boolean deleted = false;
    @Column(name = "available_before_deleted")
    private Boolean availableBeforeDeleted;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public MenuItem() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    
    public int getSoldCount() { return soldCount; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public Boolean getAvailableBeforeDeleted() { return availableBeforeDeleted; }
    public void setAvailableBeforeDeleted(Boolean availableBeforeDeleted) { this.availableBeforeDeleted = availableBeforeDeleted; }
}

