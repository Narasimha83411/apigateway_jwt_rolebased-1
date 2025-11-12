package com.auth_service.Authservice.exception;

import java.time.LocalDateTime;

public record ErorrMessages(LocalDateTime timestamp,
                            String message,
                            String details,
                            String errorCode) {
}
