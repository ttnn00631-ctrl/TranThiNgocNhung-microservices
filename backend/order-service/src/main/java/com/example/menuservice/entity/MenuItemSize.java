package com.example.menuservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Size của một món (M/L...) và số tiền cộng thêm so với giá gốc. */
@Entity
@Table(name = "menu_item_sizes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"menu_item_id", "size_name"}))
public class MenuItemSize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(name = "size_name", nullable = false, length = 20)
    private String sizeName;

    @Column(name = "extra_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraPrice;

    public MenuItemSize() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    public String getSizeName() { return sizeName; }
    public void setSizeName(String sizeName) { this.sizeName = sizeName; }

    public BigDecimal getExtraPrice() { return extraPrice; }
    public void setExtraPrice(BigDecimal extraPrice) { this.extraPrice = extraPrice; }
}
