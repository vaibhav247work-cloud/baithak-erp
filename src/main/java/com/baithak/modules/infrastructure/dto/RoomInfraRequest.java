package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RoomInfraRequest(
        @NotNull(message = "Item ID is required") @JsonProperty("item_id") Integer itemId,

        @NotNull(message = "Quantity is required") @Min(value = 0, message = "Quantity must be >= 0") Integer quantity,

        @JsonProperty("condition_status") String conditionStatus,

        String notes) {
}
