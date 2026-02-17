package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VendorResponse(
        @JsonProperty("vendor_id") Integer vendorId,
        @JsonProperty("vendor_name") String vendorName,
        @JsonProperty("contact_person") String contactPerson,
        String email, String mobile, String address,
        @JsonProperty("is_active") Boolean isActive) {
}
