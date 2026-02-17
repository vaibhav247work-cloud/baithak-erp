package com.baithak.modules.schedule.dto;

import com.baithak.modules.schedule.entity.RoleType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record AttendanceResponse(
        @JsonProperty("attendance_id") Integer attendanceId,
        @JsonProperty("session_id") Integer sessionId,
        @JsonProperty("nirupankarte_id") Integer nirupankarteId,
        @JsonProperty("nirupankarte_name") String nirupankarteName,
        @JsonProperty("is_present") Boolean isPresent,
        @JsonProperty("role_type") RoleType roleType,
        String remarks,
        @JsonProperty("marked_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime markedAt) {
}
