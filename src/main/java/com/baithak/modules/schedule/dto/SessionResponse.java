package com.baithak.modules.schedule.dto;

import com.baithak.modules.schedule.entity.SessionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SessionResponse(
        @JsonProperty("session_id") Integer sessionId,
        @JsonProperty("schedule_id") Integer scheduleId,
        @JsonProperty("baithak_name") String baithakName,
        @JsonProperty("type_name") String typeName,
        @JsonProperty("session_date") LocalDate sessionDate,
        String topic,
        String notes,
        SessionStatus status,
        @JsonProperty("primary_nirupankarte_id") Integer primaryNirupankarteId,
        @JsonProperty("primary_nirupankarte_name") String primaryNirupankarteName,
        @JsonProperty("substitute_nirupankarte_id") Integer substituteNirupankarteId,
        @JsonProperty("substitute_nirupankarte_name") String substituteNirupankarteName,
        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt) {
}
