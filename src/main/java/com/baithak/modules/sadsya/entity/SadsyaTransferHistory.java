package com.baithak.modules.sadsya.entity;

import com.baithak.modules.baithak.entity.Baithak;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Sadsya transfer history — audit trail for Sadsya transfers between Baithaks.
 */
@Entity
@Table(name = "sadsya_transfer_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SadsyaTransferHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id")
    private Integer transferId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sadsya_id", nullable = false)
    private Sadsya sadsya;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_baithak_id", nullable = false)
    private Baithak fromBaithak;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_baithak_id", nullable = false)
    private Baithak toBaithak;

    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Column(length = 255)
    private String reason;

    @Column(name = "transferred_by")
    private Integer transferredBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
