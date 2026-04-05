package com.ranjan.fms.controller;

import com.ranjan.fms.dto.DashboardSummaryResponse;
import com.ranjan.fms.model.Role;
import com.ranjan.fms.security.RequireRoles;
import com.ranjan.fms.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @RequireRoles({Role.VIEWER, Role.ANALYST, Role.ADMIN})
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }
}
