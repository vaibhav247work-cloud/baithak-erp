package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SetCreditLimitDTO(
        @NotNull(message = "Credit limit is required") @JsonProperty("credit_limit") BigDecimal creditLimit) {
}
