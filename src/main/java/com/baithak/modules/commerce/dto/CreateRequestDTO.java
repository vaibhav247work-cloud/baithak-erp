package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateRequestDTO(
        @NotNull(message = "Baithak ID is required") @JsonProperty("baithak_id") Integer baithakId,
        @NotNull(message = "Sadsya ID is required") @JsonProperty("sadsya_id") Integer sadsyaId,
        String remarks,
        @NotEmpty(message = "At least one item required") List<RequestItemDTO> items) {
}
