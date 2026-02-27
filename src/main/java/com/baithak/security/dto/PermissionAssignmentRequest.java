package com.baithak.security.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

/**
 * Request DTO for assigning granular custom permissions to a user.
 */
public record PermissionAssignmentRequest(
        @NotNull(message = "Permissions set cannot be null") Set<String> permissions) {
}
