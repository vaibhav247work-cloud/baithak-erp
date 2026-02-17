package com.baithak.modules.nirupankarte.dto;

import com.baithak.modules.nirupankarte.entity.Specialization;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * Response DTO for Nirupankarte data.
 */
public record NirupankarteResponse(

        @JsonProperty("nirupankarte_id") Integer nirupankarteId,

        @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        String email,

        String mobile,

        @JsonProperty("lecture_roll") String lectureRoll,

        Specialization specialization,

        @JsonProperty("experience_years") Integer experienceYears,

        String qualification,

        @JsonProperty("is_active") Boolean isActive,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,

        @JsonProperty("updated_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt) {
}
