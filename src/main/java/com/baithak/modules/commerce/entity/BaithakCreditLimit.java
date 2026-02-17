package com.baithak.modules.commerce.entity;

import com.baithak.modules.baithak.entity.Baithak;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "baithak_credit_limits")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakCreditLimit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "credit_limit_id")
    private Integer creditLimitId;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithak_id", nullable = false, unique = true)
    private Baithak baithak;
    @Column(name = "credit_limit", nullable = false, precision = 14, scale = 2)
    private BigDecimal creditLimit = BigDecimal.ZERO;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "updated_by")
    private Integer updatedBy;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }
}
