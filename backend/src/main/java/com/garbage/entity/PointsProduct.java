package com.garbage.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "points_product")
public class PointsProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private String image;

    @Column(nullable = false)
    private Integer pointsRequired;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer sold = 0;

    @Enumerated(EnumType.STRING)
    private ProductType type = ProductType.PHYSICAL;

    private Boolean available = true;

    private Integer sort;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ProductType {
        PHYSICAL,
        COUPON
    }
}
