package com.baithak.modules.schedule.repository;

import com.baithak.modules.schedule.entity.BaithakSchedule;
import com.baithak.modules.schedule.entity.DayOfWeekEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface BaithakScheduleRepository extends JpaRepository<BaithakSchedule, Integer> {

    List<BaithakSchedule> findByBaithak_BaithakId(Integer baithakId);

    /**
     * Overlap detection: active schedules for the same baithak+day where times
     * overlap.
     * Two intervals [s1,e1) and [s2,e2) overlap iff s1 < e2 AND s2 < e1.
     */
    @Query("SELECT COUNT(s) FROM BaithakSchedule s " +
            "WHERE s.baithak.baithakId = :baithakId " +
            "AND s.dayOfWeek = :dayOfWeek " +
            "AND s.isActive = true " +
            "AND s.startTime < :endTime " +
            "AND s.endTime > :startTime")
    long countOverlapping(Integer baithakId, DayOfWeekEnum dayOfWeek, LocalTime startTime, LocalTime endTime);
}
