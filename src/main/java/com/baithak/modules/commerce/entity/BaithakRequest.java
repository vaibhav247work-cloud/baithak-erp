package com.baithak.modules.commerce.entity;

import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.modules.sadsya.entity.Sadsya;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "baithak_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithak_id", nullable = false)
    private Baithak baithak;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raised_by_sadsya_id", nullable = false)
    private Sadsya raisedBySadsya;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.ORDER_RECEIVED;
    @Column(columnDefinition = "TEXT")
    private String remarks;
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
