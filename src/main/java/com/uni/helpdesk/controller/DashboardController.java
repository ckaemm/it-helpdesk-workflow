package com.uni.helpdesk.controller;

import com.uni.helpdesk.domain.DashboardSummary;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API controller for the service dashboard.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummary getSummary(
            @RequestHeader(value = "X-User-Role", required = false) UserRole callerRole) {
        return dashboardService.getSummary(callerRole);
    }
}
