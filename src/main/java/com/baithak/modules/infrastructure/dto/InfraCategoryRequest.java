package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record InfraCategoryRequest(
        @NotBlank(message = "Category name is required") @JsonProperty("category_name") String categoryName,
        String description) {
}
