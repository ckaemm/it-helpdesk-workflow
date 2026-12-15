package com.uni.helpdesk.controller;

import com.uni.helpdesk.dto.HealthResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Liveness endpoint used by Docker Compose healthchecks and smoke tests.
 */
@RestController
public class HealthController {

    static final String SERVICE_NAME = "it-helpdesk";

    @GetMapping("/health")
    public HealthResponse health() {
        return HealthResponse.up(SERVICE_NAME);
    }
}
