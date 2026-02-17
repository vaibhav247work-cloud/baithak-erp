package com.baithak.modules.schedule.dto;

import com.baithak.modules.schedule.entity.DayOfWeekEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalTime;

public record ScheduleResponse(
        @JsonProperty("schedule_id") Integer scheduleId,
        @JsonProperty("baithak_id") Integer baithakId,
        @JsonProperty("baithak_name") String baithakName,
        @JsonProperty("type_id") Integer typeId,
        @JsonProperty("type_name") String typeName,
        @JsonProperty("day_of_week") DayOfWeekEnum dayOfWeek,
        @JsonFormat(pattern = "HH:mm") @JsonProperty("start_time") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") @JsonProperty("end_time") LocalTime endTime,
        @JsonProperty("is_active") Boolean isActive) {
}
