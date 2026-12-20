package com.example.softwarecompany.api;

import com.example.softwarecompany.dto.DashboardStats;
import com.example.softwarecompany.dto.DeveloperWorkload;
import com.example.softwarecompany.service.DashboardService;
import com.example.softwarecompany.service.DeveloperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StatsApiController {
    private final DashboardService dashboardService;
    private final DeveloperService developerService;

    public StatsApiController(DashboardService dashboardService, DeveloperService developerService) {
        this.dashboardService = dashboardService;
        this.developerService = developerService;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return dashboardService.getStats();
    }

    @GetMapping("/workload")
    public List<DeveloperWorkload> workload() {
        return developerService.getWorkloads();
    }
}
