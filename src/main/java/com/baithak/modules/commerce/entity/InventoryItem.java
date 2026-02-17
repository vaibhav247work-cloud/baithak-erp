package com.baithak.modules.commerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer itemId;
    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;
    @Column(name = "item_code", unique = true, length = 50)
    private String itemCode;
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    private ItemType itemType = ItemType.STOCK;
    @Column(length = 100)
    private String category;
    @Column(length = 30)
    private String unit = "PCS";
    @Column(name = "sadsya_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sadsyaPrice = BigDecimal.ZERO;
    @Column(name = "vendor_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal vendorPrice = BigDecimal.ZERO;
    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand = 0;
    @Column(name = "reorder_level")
    private Integer reorderLevel = 0;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;
    @Column(name = "requires_advance", nullable = false)
    private Boolean requiresAdvance = false;
    @Column(name = "advance_percentage", precision = 5, scale = 2)
    private BigDecimal advancePercentage = BigDecimal.ZERO;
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
