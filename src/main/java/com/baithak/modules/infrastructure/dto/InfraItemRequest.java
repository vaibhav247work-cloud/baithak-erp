package com.baithak.modules.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InfraItemRequest(
                @NotNull(message = "Category ID is required") @JsonProperty("category_id") Integer categoryId,

                @NotBlank(message = "Item name is required") @JsonProperty("item_name") String itemName,

                String description) {
}
