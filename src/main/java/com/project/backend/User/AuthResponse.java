package com.project.backend.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * AuthResponse — DTO returned to the frontend after a successful login or registration.
 *
 * The {@code id} field is a UUID to match {@link User#id}.
 * The frontend stores this in AuthContext as the user's identifier.
 *
 * Note: {@code id} was previously typed as Long — this caused a compilation error
 * because {@link User#id} is {@code UUID}. Fixed to UUID.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private String githubUsername;
    private UUID id; // matches User#id which is GenerationType.UUID → UUID type
}

