package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.VendorStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record VendorConfirmDTO(
        @NotNull(message = "Vendor status is required") @JsonProperty("vendor_status") VendorStatus vendorStatus) {
}
