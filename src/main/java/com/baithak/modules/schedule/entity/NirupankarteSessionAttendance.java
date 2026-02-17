package com.baithak.modules.schedule.entity;

import com.baithak.modules.nirupankarte.entity.Nirupankarte;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * NirupankarteSessionAttendance — tracks teacher attendance for a session.
 * Unique on (session_id, nirupankarte_id).
 */
@Entity
@Table(name = "nirupankarte_session_attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NirupankarteSessionAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    private Integer attendanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private BaithakSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nirupankarte_id", nullable = false)
    private Nirupankarte nirupankarte;

    @Column(name = "is_present", nullable = false)
    private Boolean isPresent = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false)
    private RoleType roleType;

    @Column(length = 255)
    private String remarks;

    @Column(name = "marked_at", nullable = false)
    private LocalDateTime markedAt;

    @Column(name = "marked_by")
    private Integer markedBy;

    @PrePersist
    protected void onCreate() {
        markedAt = LocalDateTime.now();
    }
}
