package com.example.softwarecompany.api;

import com.example.softwarecompany.dto.ProjectForm;
import com.example.softwarecompany.dto.TaskForm;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.service.ProjectService;
import com.example.softwarecompany.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectApiController {
    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectApiController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<Project> list(@RequestParam(required = false) ProjectStatus status) {
        return projectService.findAll(status);
    }

    @GetMapping("/{id}")
    public Project get(@PathVariable Long id) {
        return projectService.getDetails(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Project create(@Valid @RequestBody ProjectForm form) {
        return projectService.create(form);
    }

    @PutMapping("/{id}")
    public Project update(@PathVariable Long id, @Valid @RequestBody ProjectForm form) {
        return projectService.update(id, form);
    }

    @PatchMapping("/{id}/status")
    public Project changeStatus(@PathVariable Long id, @RequestParam ProjectStatus value) {
        return projectService.changeStatus(id, value);
    }

    @PostMapping("/{id}/members/{developerId}")
    public Project addMember(@PathVariable Long id, @PathVariable Long developerId) {
        projectService.addMember(id, developerId);
        return projectService.getDetails(id);
    }

    @DeleteMapping("/{id}/members/{developerId}")
    public Project removeMember(@PathVariable Long id, @PathVariable Long developerId) {
        projectService.removeMember(id, developerId);
        return projectService.getDetails(id);
    }

    @PostMapping("/{id}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public Task addTask(@PathVariable Long id, @Valid @RequestBody TaskForm form) {
        return taskService.assign(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }
}
