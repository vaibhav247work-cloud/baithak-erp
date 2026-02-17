package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateDeliveryDTO(
        @NotNull(message = "Request ID is required") @JsonProperty("request_id") Integer requestId,
        @NotEmpty(message = "At least one item required") List<RequestItemDTO> items) {
}
