package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.POStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseOrderResponse(
        @JsonProperty("po_id") Integer poId,
        @JsonProperty("vendor_id") Integer vendorId,
        @JsonProperty("vendor_name") String vendorName,
        POStatus status,
        @JsonProperty("total_amount") BigDecimal totalAmount,
        @JsonProperty("order_date") LocalDate orderDate,
        @JsonProperty("expected_delivery_date") LocalDate expectedDeliveryDate,
        String remarks) {
}
