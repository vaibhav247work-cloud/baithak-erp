package com.baithak.modules.baithak.dto;

import com.baithak.modules.baithak.entity.BaithakType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Request DTO for creating or updating a Baithak.
 */
public record BaithakRequest(

        @NotBlank(message = "Baithak name is required") @JsonProperty("baithak_name") String baithakName,

        @NotNull(message = "Baithak type is required") @JsonProperty("baithak_type") BaithakType baithakType,

        @JsonProperty("parent_baithak_id") Integer parentBaithakId,

        @JsonProperty("baithakroom_id") Integer baithakroomId,

        @JsonProperty("mukhya_sadsya_name") String mukhyaSadsyaName,

        @JsonProperty("contact_mobile") String contactMobile,

        @JsonProperty("contact_email") @Email(message = "Invalid contact email format") String contactEmail,

        @JsonProperty("registration_date") LocalDate registrationDate,

        @PositiveOrZero(message = "Total male must be >= 0") @JsonProperty("total_male") Integer totalMale,

        @PositiveOrZero(message = "Total female must be >= 0") @JsonProperty("total_female") Integer totalFemale) {
}
