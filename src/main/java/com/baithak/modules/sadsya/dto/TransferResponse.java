package com.baithak.modules.sadsya.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for transfer history records.
 */
public record TransferResponse(

        @JsonProperty("transfer_id") Integer transferId,

        @JsonProperty("sadsya_id") Integer sadsyaId,

        @JsonProperty("sadsya_no") String sadsyaNo,

        @JsonProperty("from_baithak_id") Integer fromBaithakId,

        @JsonProperty("from_baithak_name") String fromBaithakName,

        @JsonProperty("to_baithak_id") Integer toBaithakId,

        @JsonProperty("to_baithak_name") String toBaithakName,

        @JsonProperty("transfer_date") LocalDate transferDate,

        String reason,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt) {
}
