package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.RequestStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateRequestStatusDTO(
                @NotNull(message = "Status is required") RequestStatus status,
                String remarks) {
}
