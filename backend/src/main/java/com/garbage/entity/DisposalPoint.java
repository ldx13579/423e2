package com.garbage.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "disposal_point")
public class DisposalPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String address;

    private Double latitude;

    private Double longitude;

    private String openTime;

    private String closeTime;

    @Enumerated(EnumType.STRING)
    private FillStatus fillStatus = FillStatus.LOW;

    private String image;

    private String description;

    private LocalDateTime lastUpdateTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastUpdateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum FillStatus {
        LOW,
        MEDIUM,
        HIGH,
        FULL
    }
}
