package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InfraCategoryResponse(
        @JsonProperty("category_id") Integer categoryId,
        @JsonProperty("category_name") String categoryName,
        String description,
        @JsonProperty("is_active") Boolean isActive) {
}
