package com.baithak.modules.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record CreditLimitResponse(
                @JsonProperty("baithak_id") Integer baithakId,
                @JsonProperty("baithak_name") String baithakName,
                @JsonProperty("credit_limit") BigDecimal creditLimit,
                @JsonProperty("outstanding") BigDecimal outstanding,
                @JsonProperty("available") BigDecimal available) {
}
