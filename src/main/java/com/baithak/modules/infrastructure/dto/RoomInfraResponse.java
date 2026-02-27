package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RoomInfraResponse(
                @JsonProperty("infra_id") Integer infraId,
                @JsonProperty("baithakroom_id") Integer baithakroomId,
                @JsonProperty("item_id") Integer itemId,
                @JsonProperty("item_name") String itemName,
                @JsonProperty("category_name") String categoryName,
                Integer quantity,
                @JsonProperty("condition_status") String conditionStatus,
                String notes) {
}
