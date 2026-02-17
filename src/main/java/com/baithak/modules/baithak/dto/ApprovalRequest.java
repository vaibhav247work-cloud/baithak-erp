package com.baithak.modules.baithak.dto;

import com.baithak.modules.baithak.entity.ApproveStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for changing a Baithak's approval status.
 */
public record ApprovalRequest(

        @NotNull(message = "Approve status is required") @JsonProperty("approve_status") ApproveStatus approveStatus) {
}
