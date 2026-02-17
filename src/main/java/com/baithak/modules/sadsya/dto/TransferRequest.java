package com.baithak.modules.sadsya.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for transferring a Sadsya to a different Baithak.
 */
public record TransferRequest(

        @NotNull(message = "Target baithak ID is required") @JsonProperty("to_baithak_id") Integer toBaithakId,

        String reason) {
}
