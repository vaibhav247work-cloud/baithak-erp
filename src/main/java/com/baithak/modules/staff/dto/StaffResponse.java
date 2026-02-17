package com.baithak.modules.staff.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for Staff data.
 */
public record StaffResponse(

        @JsonProperty("staff_id") Integer staffId,

        @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        String email,

        String mobile,

        String designation,

        @JsonProperty("dept_id") Integer deptId,

        @JsonProperty("dept_name") String deptName,

        BigDecimal salary,

        @JsonProperty("date_of_joining") LocalDate dateOfJoining,

        @JsonProperty("is_active") Boolean isActive,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,

        @JsonProperty("updated_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt) {
}
