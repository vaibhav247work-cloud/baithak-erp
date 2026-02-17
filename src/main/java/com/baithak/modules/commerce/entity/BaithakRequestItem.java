package com.baithak.modules.commerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "baithak_request_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakRequestItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_item_id")
    private Integer requestItemId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private BaithakRequest request;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private InventoryItem item;
    @Column(name = "requested_quantity", nullable = false)
    private Integer requestedQuantity;
    @Column(name = "allocated_quantity", nullable = false)
    private Integer allocatedQuantity = 0;
    @Column(name = "delivered_quantity", nullable = false)
    private Integer deliveredQuantity = 0;
    @Enumerated(EnumType.STRING)
    @Column(name = "vendor_status")
    private VendorStatus vendorStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestItemStatus status = RequestItemStatus.PENDING;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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
