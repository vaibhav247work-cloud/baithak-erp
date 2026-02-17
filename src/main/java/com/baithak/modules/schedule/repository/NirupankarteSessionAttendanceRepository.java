package com.baithak.modules.schedule.repository;

import com.baithak.modules.schedule.entity.NirupankarteSessionAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NirupankarteSessionAttendanceRepository extends JpaRepository<NirupankarteSessionAttendance, Integer> {

    List<NirupankarteSessionAttendance> findBySession_SessionId(Integer sessionId);

    boolean existsBySession_SessionIdAndNirupankarte_NirupankarteId(Integer sessionId, Integer nirupankarteId);
}
