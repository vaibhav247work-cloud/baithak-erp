package com.baithak.modules.schedule.repository;

import com.baithak.modules.schedule.entity.BaithakSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface BaithakSessionRepository extends JpaRepository<BaithakSession, Integer> {

    boolean existsBySchedule_ScheduleIdAndSessionDate(Integer scheduleId, LocalDate sessionDate);

    /**
     * Check double-booking: is a nirupankarte already assigned (primary or
     * substitute)
     * to another session on the same date whose schedule overlaps in time?
     */
    @Query("SELECT COUNT(s) FROM BaithakSession s " +
            "JOIN s.schedule sch " +
            "WHERE s.sessionDate = :sessionDate " +
            "AND (s.primaryNirupankarte.nirupankarteId = :nirupankarteId " +
            "     OR s.substituteNirupankarte.nirupankarteId = :nirupankarteId) " +
            "AND sch.startTime < :endTime " +
            "AND sch.endTime > :startTime")
    long countDoubleBooking(Integer nirupankarteId, LocalDate sessionDate,
            java.time.LocalTime startTime, java.time.LocalTime endTime);
}
