package com.baithak.modules.baithakroom.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for Baithakroom data.
 */
public record BaithakroomResponse(

        @JsonProperty("baithakroom_id") Integer baithakroomId,

        @JsonProperty("room_name") String roomName,

        String district,

        @JsonProperty("village_city") String villageCity,

        String address,

        String state,

        String pincode,

        BigDecimal latitude,

        BigDecimal longitude,

        Integer capacity,

        @JsonProperty("internet_type") String internetType,

        @JsonProperty("internet_speed_mbps") BigDecimal internetSpeedMbps,

        @JsonProperty("is_active") Boolean isActive,

        @JsonProperty("created_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt,

        @JsonProperty("updated_at") @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime updatedAt) {
}
