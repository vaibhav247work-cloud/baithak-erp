package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record AdvancePaymentDTO(
        @NotNull(message = "Request item ID is required") @JsonProperty("request_item_id") Integer requestItemId,
        @NotNull(message = "Baithak ID is required") @JsonProperty("baithak_id") Integer baithakId,
        @jakarta.validation.Valid @NotNull(message = "Payment details required") PaymentRequest payment) {
}
