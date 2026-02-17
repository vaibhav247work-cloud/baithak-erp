package com.baithak.security.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

/**
 * Request DTO for creating a new user with roles.
 * Used by POST /api/auth/register
 */
public record CreateUserRequest(
        @NotBlank(message = "First name is required") String firstName,

        String lastName,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,

        @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,

        @Pattern(regexp = "^\\d{10,20}$", message = "Mobile must be 10-20 digits") String mobile,

        String altMobile,
        String address,
        String area,
        String city,
        String state,
        String pincode,
        String education,
        String businessInfo,

        @NotEmpty(message = "At least one role is required") Set<String> roleNames) {
}
