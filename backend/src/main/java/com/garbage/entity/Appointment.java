package com.garbage.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "appointment")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GarbageType garbageType;

    private String garbageDescription;

    private String image;

    @Column(nullable = false)
    private String address;

    private Double latitude;

    private Double longitude;

    private String contactName;

    private String contactPhone;

    private LocalDateTime appointmentTime;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @ManyToOne
    @JoinColumn(name = "assigned_worker_id")
    private User assignedWorker;

    private String remark;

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

    public enum GarbageType {
        LARGE,
        RECYCLABLE
    }

    public enum Status {
        PENDING,
        ASSIGNED,
        ACCEPTED,
        ON_THE_WAY,
        PROCESSING,
        COMPLETED,
        CANCELLED
    }
}
