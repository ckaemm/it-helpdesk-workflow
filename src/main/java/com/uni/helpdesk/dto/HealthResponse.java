package com.uni.helpdesk.dto;

/**
 * Response body of the {@code /health} endpoint.
 */
public record HealthResponse(String status, String service) {

    public static HealthResponse up(String service) {
        return new HealthResponse("UP", service);
    }
}
