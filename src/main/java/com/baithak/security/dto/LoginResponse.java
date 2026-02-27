package com.baithak.security.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;

/**
 * Login response containing tokens and user info with multiple roles.
 */
public record LoginResponse(
                @JsonProperty("access_token") String accessToken,

                @JsonProperty("refresh_token") String refreshToken,

                @JsonProperty("token_type") String tokenType,

                @JsonProperty("expires_in") Long expiresIn,

                @JsonProperty("user_info") UserInfo userInfo) {
        				public record UserInfo(
                        @JsonProperty("user_id") Integer userId,
                        String email,
                        @JsonProperty("first_name") String firstName,
                        @JsonProperty("last_name") String lastName,
                        Set<String> roles,
                        Set<String> permissions) {
        }
}
