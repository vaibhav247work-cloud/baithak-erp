package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CreatePurchaseOrderDTO(
                @NotNull(message = "Vendor ID is required") @JsonProperty("vendor_id") Integer vendorId,
                @JsonProperty("order_date") LocalDate orderDate,
                @JsonProperty("expected_delivery_date") LocalDate expectedDeliveryDate,
                String remarks,
                @NotEmpty(message = "At least one item required") List<POItemDTO> items) {
}
