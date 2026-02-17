package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.RequestItemStatus;
import com.baithak.modules.commerce.entity.VendorStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RequestItemResponse(
        @JsonProperty("request_item_id") Integer requestItemId,
        @JsonProperty("item_id") Integer itemId,
        @JsonProperty("item_name") String itemName,
        @JsonProperty("requested_quantity") Integer requestedQuantity,
        @JsonProperty("allocated_quantity") Integer allocatedQuantity,
        @JsonProperty("delivered_quantity") Integer deliveredQuantity,
        @JsonProperty("vendor_status") VendorStatus vendorStatus,
        RequestItemStatus status) {
}
