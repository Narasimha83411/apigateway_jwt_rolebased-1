package com.auth_service.Authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "USER NAME IS REQUIRED")
        String userName,
                            @NotBlank(message = "PASSWORS IS REQUIRED")
                            String password) {
}
