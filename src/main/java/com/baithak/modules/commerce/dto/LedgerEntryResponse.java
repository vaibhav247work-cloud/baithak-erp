package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.TransactionType;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record LedgerEntryResponse(
        @JsonProperty("ledger_id") Integer ledgerId,
        @JsonProperty("item_id") Integer itemId,
        @JsonProperty("transaction_type") TransactionType transactionType,
        @JsonProperty("reference_type") String referenceType,
        @JsonProperty("reference_id") Integer referenceId,
        Integer quantity,
        @JsonProperty("balance_after") Integer balanceAfter,
        String notes,
        @JsonProperty("created_at") LocalDateTime createdAt) {
}
