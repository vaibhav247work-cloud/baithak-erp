package com.baithak.modules.sadsya.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/**
 * Request DTO for updating Sadsya details (no password/email/sadsya_no change).
 */
public record SadsyaUpdateRequest(

        @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        String mobile,

        @JsonProperty("date_of_birth") LocalDate dateOfBirth) {
}
