package com.kwed.dashboard;

import com.kwed.dashboard.dto.DashboardResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events/{eventId}/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable("eventId") Long eventId) {
        DashboardResponse dashboard = dashboardService.getDashboard(eventId);
        return ResponseEntity.ok(dashboard);
    }
}

