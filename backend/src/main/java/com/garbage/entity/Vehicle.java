package com.garbage.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicle")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String plateNumber;

    private String model;

    @Enumerated(EnumType.STRING)
    private VehicleType type;

    private Double capacity;

    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    private Double currentLatitude;

    private Double currentLongitude;

    private String driverName;

    private String driverPhone;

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

    public enum VehicleType {
        COMPACTOR,
        RECYCLABLE,
        HAZARDOUS,
        OTHER
    }

    public enum Status {
        AVAILABLE,
        ON_ROUTE,
        MAINTENANCE,
        UNAVAILABLE
    }
}
