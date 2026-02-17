package com.baithak.modules.commerce.entity;

import com.baithak.modules.baithak.entity.Baithak;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "baithak_advance_payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakAdvancePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "advance_id")
    private Integer advanceId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_item_id", nullable = false)
    private BaithakRequestItem requestItem;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithak_id", nullable = false)
    private Baithak baithak;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false)
    private PaymentMode paymentMode;
    @Column(name = "reference_note", length = 255)
    private String referenceNote;
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "created_by")
    private Integer createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
