package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record GenerateBillDTO(
        @NotNull(message = "Delivery ID is required") @JsonProperty("delivery_id") Integer deliveryId) {
}
