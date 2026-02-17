package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.ItemType;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record InventoryItemResponse(
        @JsonProperty("item_id") Integer itemId,
        @JsonProperty("item_name") String itemName,
        @JsonProperty("item_code") String itemCode,
        @JsonProperty("item_type") ItemType itemType,
        String category, String unit,
        @JsonProperty("sadsya_price") BigDecimal sadsyaPrice,
        @JsonProperty("vendor_price") BigDecimal vendorPrice,
        @JsonProperty("quantity_on_hand") Integer quantityOnHand,
        @JsonProperty("reorder_level") Integer reorderLevel,
        @JsonProperty("vendor_id") Integer vendorId,
        @JsonProperty("vendor_name") String vendorName,
        @JsonProperty("requires_advance") Boolean requiresAdvance,
        @JsonProperty("advance_percentage") BigDecimal advancePercentage,
        @JsonProperty("is_active") Boolean isActive) {
}
