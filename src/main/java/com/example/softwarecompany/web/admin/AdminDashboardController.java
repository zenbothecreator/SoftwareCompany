package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.service.DashboardService;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.ProjectService;
import com.example.softwarecompany.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final DashboardService dashboardService;
    private final DeveloperService developerService;
    private final ProjectService projectService;
    private final TicketService ticketService;

    public AdminDashboardController(DashboardService dashboardService, DeveloperService developerService,
                                    ProjectService projectService, TicketService ticketService) {
        this.dashboardService = dashboardService;
        this.developerService = developerService;
        this.projectService = projectService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("workloads", developerService.getWorkloads().stream().limit(6).toList());
        model.addAttribute("queue", ticketService.getQueue().stream().limit(5).toList());
        model.addAttribute("projects", projectService.findAll(null).stream().limit(5).toList());
        model.addAttribute("pendingProjects", projectService.findAll(ProjectStatus.PENDING));
        model.addAttribute("taskStatuses", TaskStatus.values());
        model.addAttribute("projectStatuses", ProjectStatus.values());
        model.addAttribute("specializations", Specialization.values());
        return "admin/dashboard";
    }
}
