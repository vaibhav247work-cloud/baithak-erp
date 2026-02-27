package com.baithak.security.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

/**
 * Request DTO for assigning or revoking roles.
 * Used by both assign and revoke endpoints.
 */
public record RoleAssignmentRequest(

        @NotEmpty(message = "At least one role name is required")
        @JsonProperty("role_names")
        Set<String> roleNames
) {
}
