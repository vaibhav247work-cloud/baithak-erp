package com.baithak.modules.schedule.entity;

import com.baithak.modules.nirupankarte.entity.Nirupankarte;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BaithakSession — actual session instance generated from a schedule.
 * Unique on (schedule_id, session_date).
 */
@Entity
@Table(name = "baithak_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaithakSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Integer sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private BaithakSchedule schedule;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(length = 255)
    private String topic;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.SCHEDULED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_nirupankarte_id")
    private Nirupankarte primaryNirupankarte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substitute_nirupankarte_id")
    private Nirupankarte substituteNirupankarte;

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
