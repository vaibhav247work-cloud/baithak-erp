package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InfraItemResponse(
                @JsonProperty("item_id") Integer itemId,
                @JsonProperty("category_id") Integer categoryId,
                @JsonProperty("category_name") String categoryName,
                @JsonProperty("item_name") String itemName,
                String description,
                @JsonProperty("is_active") Boolean isActive) {
}
