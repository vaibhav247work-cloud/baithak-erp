package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record AllocationRequest(
        @NotNull(message = "Request item ID is required") @JsonProperty("request_item_id") Integer requestItemId,
        @NotNull(message = "Quantity is required") @Min(1) Integer quantity) {
}
