package com.baithak.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import java.util.Set;

/**
 * Request DTO for updating an existing user.
 * Password and roles can optionally be updated.
 */
public record UpdateUserRequest(
        String firstName,
        String lastName,

        @Email(message = "Invalid email format") String email,

        @Pattern(regexp = "^\\d{10,20}$", message = "Mobile must be 10-20 digits") String mobile,

        String altMobile,
        String address,
        String area,
        String city,
        String state,
        String pincode,
        String education,
        String businessInfo,

        Set<String> roleNames // optional — if provided, replaces all roles
) {
}
