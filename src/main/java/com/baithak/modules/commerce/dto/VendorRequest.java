package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record VendorRequest(
        @NotBlank(message = "Vendor name is required") @JsonProperty("vendor_name") String vendorName,
        @JsonProperty("contact_person") String contactPerson,
        String email, String mobile, String address) {
}
