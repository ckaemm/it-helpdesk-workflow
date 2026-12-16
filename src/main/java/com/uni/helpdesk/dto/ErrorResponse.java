package com.uni.helpdesk.dto;

import java.time.Instant;

/**
 * Structured error payload returned by REST exception handlers.
 */
public record ErrorResponse(
        String error,
        String message,
        Instant timestamp) {
}
