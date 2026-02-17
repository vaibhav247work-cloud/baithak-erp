package com.baithak.modules.schedule.dto;

import com.baithak.modules.schedule.entity.DayOfWeekEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record ScheduleRequest(
        @NotNull(message = "Baithak ID is required") @JsonProperty("baithak_id") Integer baithakId,

        @NotNull(message = "Type ID is required") @JsonProperty("type_id") Integer typeId,

        @NotNull(message = "Day of week is required") @JsonProperty("day_of_week") DayOfWeekEnum dayOfWeek,

        @NotNull(message = "Start time is required") @JsonFormat(pattern = "HH:mm") @JsonProperty("start_time") LocalTime startTime,

        @NotNull(message = "End time is required") @JsonFormat(pattern = "HH:mm") @JsonProperty("end_time") LocalTime endTime) {
}
