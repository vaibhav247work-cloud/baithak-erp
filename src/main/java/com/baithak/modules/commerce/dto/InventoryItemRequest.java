package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.ItemType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InventoryItemRequest(
        @NotBlank(message = "Item name is required") @JsonProperty("item_name") String itemName,
        @JsonProperty("item_code") String itemCode,
        @JsonProperty("item_type") ItemType itemType,
        String category,
        String unit,
        @NotNull(message = "Sadsya price is required") @DecimalMin("0.00") @JsonProperty("sadsya_price") BigDecimal sadsyaPrice,
        @NotNull(message = "Vendor price is required") @DecimalMin("0.00") @JsonProperty("vendor_price") BigDecimal vendorPrice,
        @JsonProperty("vendor_id") Integer vendorId,
        @JsonProperty("requires_advance") Boolean requiresAdvance,
        @JsonProperty("advance_percentage") BigDecimal advancePercentage) {
}
