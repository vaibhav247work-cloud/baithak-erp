package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record POItemDTO(
        @NotNull(message = "Item ID is required") @JsonProperty("item_id") Integer itemId,
        @NotNull(message = "Quantity is required") @Min(1) Integer quantity,
        @NotNull(message = "Unit price is required") @DecimalMin("0.01") @JsonProperty("unit_price") BigDecimal unitPrice) {
}
