package com.baithak.modules.schedule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TypeResponse(
        @JsonProperty("type_id") Integer typeId,
        @JsonProperty("type_name") String typeName,
        String description,
        @JsonProperty("is_active") Boolean isActive) {
}
