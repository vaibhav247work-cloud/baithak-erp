package com.baithak.modules.baithakroom.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Baithakroom entity — physical location where Baithaks are conducted.
 * Stores room details, GPS coordinates, capacity, and internet specs.
 */
@Entity
@Table(name = "baithakrooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Baithakroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "baithakroom_id")
    private Integer baithakroomId;

    @Column(name = "room_name", nullable = false, length = 150)
    private String roomName;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(name = "village_city", nullable = false, length = 100)
    private String villageCity;

    @Column(length = 255)
    private String address;

    @Column(length = 50)
    private String state;

    @Column(length = 20)
    private String pincode;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    private Integer capacity;

    @Column(name = "internet_type", length = 50)
    private String internetType;

    @Column(name = "internet_speed_mbps", precision = 6, scale = 2)
    private BigDecimal internetSpeedMbps;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private Integer createdBy;

    @Column(name = "updated_by")
    private Integer updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
