package com.baithak.modules.baithakroom.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request DTO for creating or updating a Baithakroom.
 */
public record BaithakroomRequest(

        @NotBlank(message = "Room name is required") @JsonProperty("room_name") String roomName,

        @NotBlank(message = "District is required") String district,

        @NotBlank(message = "Village/City is required") @JsonProperty("village_city") String villageCity,

        String address,

        String state,

        String pincode,

        @DecimalMin(value = "-90.0", message = "Latitude must be >= -90") @DecimalMax(value = "90.0", message = "Latitude must be <= 90") BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be >= -180") @DecimalMax(value = "180.0", message = "Longitude must be <= 180") BigDecimal longitude,

        @Positive(message = "Capacity must be greater than 0") Integer capacity,

        @JsonProperty("internet_type") String internetType,

        @PositiveOrZero(message = "Internet speed must be >= 0") @JsonProperty("internet_speed_mbps") BigDecimal internetSpeedMbps) {
}
