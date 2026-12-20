package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.dto.DeveloperWorkload;
import com.example.softwarecompany.dto.ProjectForm;
import com.example.softwarecompany.dto.TaskForm;
import com.example.softwarecompany.exception.BusinessException;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.service.ClientService;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.ProjectService;
import com.example.softwarecompany.service.TaskService;
import com.example.softwarecompany.service.TicketService;
import com.example.softwarecompany.web.WebUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/projects")
public class AdminProjectController {
    private final ProjectService projectService;
    private final ClientService clientService;
    private final DeveloperService developerService;
    private final TaskService taskService;
    private final TicketService ticketService;

    public AdminProjectController(ProjectService projectService, ClientService clientService,
                                  DeveloperService developerService, TaskService taskService,
                                  TicketService ticketService) {
        this.projectService = projectService;
        this.clientService = clientService;
        this.developerService = developerService;
        this.taskService = taskService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) ProjectStatus status, Model model) {
        model.addAttribute("projects", projectService.findAll(status));
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/projects";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Project project = projectService.getDetails(id);
        Map<Long, DeveloperWorkload> workloads = developerService.getWorkloads().stream()
                .collect(Collectors.toMap(w -> w.developer().getId(), Function.identity()));
        model.addAttribute("project", project);
        model.addAttribute("availableDevelopers", projectService.findAvailableDevelopers(project));
        model.addAttribute("allDevelopers", developerService.search(null, null, "specialization"));
        model.addAttribute("workloads", workloads);
        model.addAttribute("tickets", ticketService.findForProject(id));
        if (!model.containsAttribute("taskForm")) {
            model.addAttribute("taskForm", new TaskForm());
        }
        return "admin/project";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(model, new ProjectForm(), null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ProjectForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, null);
        }
        try {
            Project project = projectService.create(form);
            redirect.addFlashAttribute("success", "Project \"" + project.getName() + "\" started");
            return "redirect:/admin/projects/" + project.getId();
        } catch (BusinessException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(model, ProjectForm.from(projectService.getDetails(id)), id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ProjectForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, id);
        }
        try {
            projectService.update(id, form);
            redirect.addFlashAttribute("success", "Project updated");
            return "redirect:/admin/projects/" + id;
        } catch (BusinessException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, id);
        }
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam ProjectStatus value,
                               RedirectAttributes redirect) {
        Project project = projectService.changeStatus(id, value);
        redirect.addFlashAttribute("success", "\"" + project.getName() + "\" is now "
                + project.getStatus().getLabel().toLowerCase());
        return "redirect:/admin/projects/" + id;
    }

    @PostMapping("/{id}/members")
    public String addMember(@PathVariable Long id, @RequestParam Long developerId, RedirectAttributes redirect) {
        projectService.addMember(id, developerId);
        Developer developer = developerService.getById(developerId);
        redirect.addFlashAttribute("success", developer.getName() + " added to the team");
        return "redirect:/admin/projects/" + id + "#team";
    }

    @PostMapping("/{id}/members/{developerId}/remove")
    public String removeMember(@PathVariable Long id, @PathVariable Long developerId,
                               RedirectAttributes redirect) {
        projectService.removeMember(id, developerId);
        redirect.addFlashAttribute("success", developerService.getById(developerId).getName()
                + " removed from the team");
        return "redirect:/admin/projects/" + id + "#team";
    }

    @PostMapping("/{id}/tasks")
    public String addTask(@PathVariable Long id, @Valid @ModelAttribute("taskForm") TaskForm form,
                          BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", WebUtils.firstError(result));
            redirect.addFlashAttribute("taskForm", form);
            return "redirect:/admin/projects/" + id + "#tasks";
        }
        try {
            Task task = taskService.assign(id, form);
            redirect.addFlashAttribute("success", "Task \"" + task.getTitle() + "\" assigned to "
                    + task.getDeveloper().getName() + " ($" + task.getCost() + ")");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("taskForm", form);
        }
        return "redirect:/admin/projects/" + id + "#tasks";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        String name = projectService.getDetails(id).getName();
        projectService.delete(id);
        redirect.addFlashAttribute("success", "Project \"" + name + "\" deleted");
        return "redirect:/admin/projects";
    }

    private String showForm(Model model, ProjectForm form, Long id) {
        model.addAttribute("form", form);
        model.addAttribute("projectId", id);
        model.addAttribute("clients", clientService.findAll());
        return "admin/project-form";
    }
}
