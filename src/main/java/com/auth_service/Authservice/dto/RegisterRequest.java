package com.auth_service.Authservice.dto;

import com.auth_service.Authservice.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
                              Long id,
                              @NotBlank(message = "")
                              String fullName,
                              @NotBlank(message = "Username is required")
                              @Email(message = "Username must be a valid email")
                              String userName,
                              @NotBlank(message = "Password is required")
                              @Size(min = 6, message = "Password must be at least 8 characters long")
                              @Pattern(
                                      regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@$%^&*])[a-zA-Z\\d!@$%^&*]{6,}$",
                                      message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character (!@$%^&*)"
                              )
                              String password,
                              @NotNull(message = "Role should not be Null select ADMIN or USER")
                              Role role
) {
}
