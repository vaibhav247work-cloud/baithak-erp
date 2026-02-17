package com.baithak.modules.schedule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record TypeRequest(
        @NotBlank(message = "Type name is required") @JsonProperty("type_name") String typeName,

        String description) {
}
