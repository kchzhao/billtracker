package com.example.billtracker.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    // BCrypt only uses the first 72 bytes of a password, so we cap the length there.
    public record RegisterRequest(
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    // Note: no password or hash in any response.
    public record UserResponse(Long id, String email) {
    }

    public record TokenResponse(String token, String tokenType, long expiresInSeconds) {
    }
}
