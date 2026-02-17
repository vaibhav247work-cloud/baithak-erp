package com.baithak.modules.commerce.dto;

import com.baithak.modules.commerce.entity.RequestStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;

public record RequestResponse(
        @JsonProperty("request_id") Integer requestId,
        @JsonProperty("baithak_id") Integer baithakId,
        @JsonProperty("baithak_name") String baithakName,
        @JsonProperty("raised_by_sadsya_id") Integer sadsyaId,
        @JsonProperty("sadsya_name") String sadsyaName,
        RequestStatus status, String remarks,
        List<RequestItemResponse> items,
        @JsonProperty("created_at") LocalDateTime createdAt) {
}
