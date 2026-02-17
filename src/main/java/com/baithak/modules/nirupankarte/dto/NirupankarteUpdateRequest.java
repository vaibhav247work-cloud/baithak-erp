package com.baithak.modules.nirupankarte.dto;

import com.baithak.modules.nirupankarte.entity.Specialization;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Request DTO for updating Nirupankarte details (no password/email change).
 */
public record NirupankarteUpdateRequest(

        @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        String mobile,

        Specialization specialization,

        @PositiveOrZero(message = "Experience years must be >= 0") @JsonProperty("experience_years") Integer experienceYears,

        String qualification) {
}
