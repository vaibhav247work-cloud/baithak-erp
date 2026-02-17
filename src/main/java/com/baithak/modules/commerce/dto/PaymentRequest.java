package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.PaymentMode;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(
        @NotNull(message = "Amount is required") @DecimalMin("0.01") BigDecimal amount,
        @NotNull(message = "Payment mode is required") @JsonProperty("payment_mode") PaymentMode paymentMode,
        @JsonProperty("reference_note") String referenceNote,
        @NotNull(message = "Payment date is required") @JsonProperty("payment_date") LocalDate paymentDate) {
}
