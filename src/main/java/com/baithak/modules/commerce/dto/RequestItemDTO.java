package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record RequestItemDTO(
        @NotNull(message = "Item ID is required") @JsonProperty("item_id") Integer itemId,
        @NotNull(message = "Quantity is required") @Min(1) Integer quantity) {
}
