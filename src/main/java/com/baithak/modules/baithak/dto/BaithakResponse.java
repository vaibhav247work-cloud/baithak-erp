package com.baithak.modules.baithak.dto;

import com.baithak.modules.baithak.entity.ApproveStatus;
import com.baithak.modules.baithak.entity.BaithakType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for Baithak data.
 */
public record BaithakResponse(

        @JsonProperty("baithak_id") Integer baithakId,

        @JsonProperty("baithak_name") String baithakName,

        @JsonProperty("baithak_type") BaithakType baithakType,

        @JsonProperty("approve_status") ApproveStatus approveStatus,

        @JsonProperty("parent_baithak_id") Integer parentBaithakId,

        @JsonProperty("parent_baithak_name") String parentBaithakName,

        @JsonProperty("baithakroom_id") Integer baithakroomId,

        @JsonProperty("baithakroom_name") String baithakroomName,

        @JsonProperty("mukhya_sadsya_name") String mukhyaSadsyaName,

        @JsonProperty("contact_mobile") String contactMobile,

        @JsonProperty("contact_email") String contactEmail,

        @JsonProperty("registration_date") LocalDate registrationDate,

        @JsonProperty("total_male") Integer totalMale,

        @JsonProperty("total_female") Integer totalFemale,

        @JsonProperty("is_active") Boolean isActive,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,

        @JsonProperty("updated_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt) {
}
