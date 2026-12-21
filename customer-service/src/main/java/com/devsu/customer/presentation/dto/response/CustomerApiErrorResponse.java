package com.devsu.customer.presentation.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public record CustomerApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> details
) {
}