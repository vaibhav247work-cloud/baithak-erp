package com.baithak.modules.commerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "baithak_allocations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "allocation_id")
    private Integer allocationId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_item_id", nullable = false)
    private BaithakRequestItem requestItem;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "allocated_by")
    private Integer allocatedBy;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
