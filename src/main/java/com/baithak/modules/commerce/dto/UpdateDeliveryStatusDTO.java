package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.DeliveryStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record UpdateDeliveryStatusDTO(
        @NotNull(message = "Status is required") DeliveryStatus status) {
}
