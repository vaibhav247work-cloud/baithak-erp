package com.baithak.modules.staff.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for updating Staff details (no password/email change).
 */
public record StaffUpdateRequest(

                @JsonProperty("first_name") String firstName,

                @JsonProperty("last_name") String lastName,

                String mobile,

                String designation,

                @JsonProperty("dept_id") Integer deptId,

                @PositiveOrZero(message = "Salary must be >= 0") BigDecimal salary,

                @JsonProperty("date_of_joining") LocalDate dateOfJoining) {
}
