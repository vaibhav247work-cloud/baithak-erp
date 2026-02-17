package com.baithak.modules.staff.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for creating a Staff member (user + staff record in one go).
 */
public record StaffRequest(

        // ---- User fields ----
        @NotBlank(message = "First name is required") @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,

        @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,

        String mobile,

        // ---- Staff fields ----
        String designation,

        @JsonProperty("dept_id") Integer deptId,

        @PositiveOrZero(message = "Salary must be >= 0") BigDecimal salary,

        @JsonProperty("date_of_joining") LocalDate dateOfJoining) {
}
