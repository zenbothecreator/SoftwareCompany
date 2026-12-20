package com.example.softwarecompany.web;

import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.service.DashboardService;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;

@Controller
public class HomeController {
    private final DeveloperService developerService;
    private final ProjectService projectService;
    private final DashboardService dashboardService;

    public HomeController(DeveloperService developerService, ProjectService projectService,
                          DashboardService dashboardService) {
        this.developerService = developerService;
        this.projectService = projectService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("services", developerService.getSpecializationSummaries());
        model.addAttribute("topDevelopers", developerService.topRated(4));
        model.addAttribute("showcase", projectService.findAll(ProjectStatus.ACTIVE).stream()
                .max(Comparator.comparingLong(Project::getDoneTaskCount)
                        .thenComparingInt(p -> p.getTasks().size()))
                .orElse(null));
        model.addAttribute("cases", projectService.findAll(null).stream()
                .filter(p -> p.getStatus() == ProjectStatus.ACTIVE || p.getStatus() == ProjectStatus.COMPLETED)
                .sorted(Comparator.comparingInt(Project::getProgress).reversed())
                .limit(3)
                .toList());
        return "index";
    }

    @GetMapping("/team")
    public String team(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Specialization specialization,
                       @RequestParam(defaultValue = "rating") String sort,
                       Model model) {
        model.addAttribute("developers", developerService.search(q, specialization, sort));
        model.addAttribute("specializations", Specialization.values());
        model.addAttribute("q", q);
        model.addAttribute("selectedSpecialization", specialization);
        model.addAttribute("sort", sort);
        return "team";
    }
}
