package com.sweetshop.dto;

import com.sweetshop.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for authentication responses.
 * Contains JWT token and user information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String tokenType;
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private String message;

    // Factory method for success response
    public static AuthResponse success(String token, Long userId, String username, 
                                       String email, String fullName, Role role) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(userId)
                .username(username)
                .email(email)
                .fullName(fullName)
                .role(role)
                .message("Authentication successful")
                .build();
    }
}
