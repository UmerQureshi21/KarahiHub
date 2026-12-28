package com.umerqureshicodes.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// BCrypt only uses the first 72 bytes of a password, so longer ones are refused rather than silently cut
public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 6, max = 72, message = "Password must be 6-72 characters") String password
) {
}
