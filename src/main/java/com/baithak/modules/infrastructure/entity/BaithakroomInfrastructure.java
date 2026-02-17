package com.baithak.modules.infrastructure.entity;

import com.baithak.modules.baithakroom.entity.Baithakroom;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * BaithakroomInfrastructure — assigns an item to a room with quantity.
 * Unique on (baithakroom_id, item_id). Cascade deletes when room is removed.
 */
@Entity
@Table(name = "baithakroom_infrastructure")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakroomInfrastructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "infra_id")
    private Integer infraId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithakroom_id", nullable = false)
    private Baithakroom baithakroom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private InfrastructureItem item;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(name = "condition_status", length = 50)
    private String conditionStatus = "GOOD";

    @Column(length = 255)
    private String notes;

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
