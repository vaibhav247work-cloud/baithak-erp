package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.RequestStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record UpdateRequestStatusDTO(
        @NotNull(message = "Status is required") RequestStatus status,
        String remarks) {
}
