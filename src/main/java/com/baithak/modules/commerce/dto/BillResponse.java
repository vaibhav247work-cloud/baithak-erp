package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.BillStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BillResponse(
        @JsonProperty("bill_id") Integer billId,
        @JsonProperty("bill_number") String billNumber,
        @JsonProperty("baithak_id") Integer baithakId,
        @JsonProperty("baithak_name") String baithakName,
        @JsonProperty("delivery_id") Integer deliveryId,
        @JsonProperty("total_amount") BigDecimal totalAmount,
        @JsonProperty("paid_amount") BigDecimal paidAmount,
        BillStatus status,
        @JsonProperty("bill_date") LocalDate billDate,
        @JsonProperty("due_date") LocalDate dueDate) {
}
