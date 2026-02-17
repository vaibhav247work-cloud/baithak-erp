package com.baithak.modules.nirupankarte.entity;

import com.baithak.security.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Nirupankarte (Teacher) entity — extends User via Table-Per-Subclass.
 * nirupankarte_id == user_id (shared PK/FK).
 * Has a unique lecture_roll, specialization (male/female/both), and experience.
 */
@Entity
@Table(name = "nirupankarte")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Nirupankarte {

    @Id
    @Column(name = "nirupankarte_id")
    private Integer nirupankarteId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "nirupankarte_id")
    private User user;

    @Column(name = "lecture_roll", nullable = false, unique = true, length = 50)
    private String lectureRoll;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specialization specialization;

    @Column(name = "experience_years", nullable = false)
    private Integer experienceYears = 0;

    @Column(length = 255)
    private String qualification;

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
