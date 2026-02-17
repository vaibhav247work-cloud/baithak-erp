package com.baithak.modules.schedule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SessionRequest(
        @NotNull(message = "Schedule ID is required") @JsonProperty("schedule_id") Integer scheduleId,

        @NotNull(message = "Session date is required") @JsonProperty("session_date") LocalDate sessionDate,

        String topic,

        @JsonProperty("primary_nirupankarte_id") Integer primaryNirupankarteId,

        @JsonProperty("substitute_nirupankarte_id") Integer substituteNirupankarteId) {
}
