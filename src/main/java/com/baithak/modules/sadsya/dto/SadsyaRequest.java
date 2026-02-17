package com.baithak.modules.sadsya.dto;

import com.baithak.modules.sadsya.entity.Gender;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Request DTO for creating a Sadsya (user + sadsya record).
 */
public record SadsyaRequest(

        @NotBlank(message = "First name is required") @JsonProperty("first_name") String firstName,

        @JsonProperty("last_name") String lastName,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,

        @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,

        String mobile,

        @NotBlank(message = "Sadsya number is required") @JsonProperty("sadsya_no") String sadsyaNo,

        @NotNull(message = "Baithak ID is required") @JsonProperty("baithak_id") Integer baithakId,

        @NotNull(message = "Gender is required") Gender gender,

        @JsonProperty("date_of_birth") LocalDate dateOfBirth) {
}
