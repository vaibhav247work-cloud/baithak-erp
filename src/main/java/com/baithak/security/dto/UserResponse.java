package com.baithak.security.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Response DTO for user data — excludes sensitive credential info.
 */
public record UserResponse(
                @JsonProperty("user_id") Integer userId,
                @JsonProperty("first_name") String firstName,
                @JsonProperty("last_name") String lastName,
                String email,
                String mobile,
                @JsonProperty("alt_mobile") String altMobile,
                String address,
                String area,
                String city,
                String state,
                String pincode,
                String education,
                @JsonProperty("business_info") String businessInfo,
                @JsonProperty("is_active") Boolean isActive,
                Set<String> roles,
                Set<String> customPermissions, // ✅ ADD THIS
                @JsonProperty("created_at") LocalDateTime createdAt,
                @JsonProperty("updated_at") LocalDateTime updatedAt) {
}
