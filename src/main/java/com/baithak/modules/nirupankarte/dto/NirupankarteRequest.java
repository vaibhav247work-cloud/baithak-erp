package com.baithak.modules.nirupankarte.dto;

import com.baithak.modules.nirupankarte.entity.Specialization;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

/**
 * Request DTO for creating a Nirupankarte (user + nirupankarte record).
 */
public record NirupankarteRequest(

        // ---- User fields ----
        @NotBlank(message = "First name is required") @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,

        @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,

        String mobile,

        // ---- Nirupankarte fields ----
        @NotBlank(message = "Lecture roll is required") @JsonProperty("lecture_roll") String lectureRoll,

        @NotNull(message = "Specialization is required") Specialization specialization,

        @PositiveOrZero(message = "Experience years must be >= 0") @JsonProperty("experience_years") Integer experienceYears,

        String qualification) {
}
