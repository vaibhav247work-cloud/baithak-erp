package com.baithak.modules.baithak.entity;

import com.baithak.modules.baithakroom.entity.Baithakroom;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Baithak entity — a class/session group with approval workflow.
 * Two types: MAIN (standalone) and SUB_BAL (child needing a parent MAIN
 * baithak).
 * Only Approved baithaks can have sadsya, schedules, sessions, and requests.
 */
@Entity
@Table(name = "baithak")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Baithak {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "baithak_id")
    private Integer baithakId;

    @Column(name = "baithak_name", nullable = false, unique = true, length = 150)
    private String baithakName;

    @Enumerated(EnumType.STRING)
    @Column(name = "baithak_type", nullable = false)
    private BaithakType baithakType;

    @Enumerated(EnumType.STRING)
    @Column(name = "approve_status", nullable = false)
    private ApproveStatus approveStatus = ApproveStatus.Pending;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_baithak_id")
    private Baithak parentBaithak;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithakroom_id")
    private Baithakroom baithakroom;

    @Column(name = "mukhya_sadsya_name", length = 150)
    private String mukhyaSadsyaName;

    @Column(name = "contact_mobile", length = 20)
    private String contactMobile;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "total_male", nullable = false)
    private Integer totalMale = 0;

    @Column(name = "total_female", nullable = false)
    private Integer totalFemale = 0;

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
