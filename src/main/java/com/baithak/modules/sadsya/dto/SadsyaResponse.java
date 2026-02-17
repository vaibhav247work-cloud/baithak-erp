package com.baithak.modules.sadsya.dto;

import com.baithak.modules.sadsya.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for Sadsya data.
 */
public record SadsyaResponse(

        @JsonProperty("sadsya_id") Integer sadsyaId,

        @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        String email,

        String mobile,

        @JsonProperty("sadsya_no") String sadsyaNo,

        @JsonProperty("baithak_id") Integer baithakId,

        @JsonProperty("baithak_name") String baithakName,

        Gender gender,

        @JsonProperty("date_of_birth") LocalDate dateOfBirth,

        @JsonProperty("is_active") Boolean isActive,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,

        @JsonProperty("updated_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt) {
}
