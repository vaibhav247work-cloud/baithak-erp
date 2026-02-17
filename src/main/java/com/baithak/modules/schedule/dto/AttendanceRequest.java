package com.baithak.modules.schedule.dto;

import com.baithak.modules.schedule.entity.RoleType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record AttendanceRequest(
        @NotNull(message = "Nirupankarte ID is required") @JsonProperty("nirupankarte_id") Integer nirupankarteId,

        @NotNull(message = "Presence status is required") @JsonProperty("is_present") Boolean isPresent,

        @NotNull(message = "Role type is required") @JsonProperty("role_type") RoleType roleType,

        String remarks) {
}
