package com.baithak.modules.sadsya.entity;

import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.security.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Sadsya (Student) entity — extends User via Table-Per-Subclass.
 * sadsya_id == user_id (shared PK/FK).
 * Belongs to exactly ONE Baithak at a time.
 */
@Entity
@Table(name = "sadsya")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sadsya {

    @Id
    @Column(name = "sadsya_id")
    private Integer sadsyaId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "sadsya_id")
    private User user;

    @Column(name = "sadsya_no", nullable = false, unique = true, length = 50)
    private String sadsyaNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baithak_id", nullable = false)
    private Baithak baithak;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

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
