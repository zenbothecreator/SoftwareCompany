package com.example.softwarecompany.api;

import com.example.softwarecompany.dto.DeveloperForm;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/developers")
public class DeveloperApiController {
    private final DeveloperService developerService;
    private final TaskService taskService;

    public DeveloperApiController(DeveloperService developerService, TaskService taskService) {
        this.developerService = developerService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<Developer> list(@RequestParam(required = false) String q,
                                @RequestParam(required = false) Specialization specialization,
                                @RequestParam(defaultValue = "name") String sort) {
        return developerService.search(q, specialization, sort);
    }

    @GetMapping("/{id}")
    public Developer get(@PathVariable Long id) {
        return developerService.getById(id);
    }

    @GetMapping("/{id}/tasks")
    public List<Task> tasks(@PathVariable Long id) {
        return taskService.findByDeveloper(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer create(@Valid @RequestBody DeveloperForm form) {
        return developerService.create(form);
    }

    @PutMapping("/{id}")
    public Developer update(@PathVariable Long id, @Valid @RequestBody DeveloperForm form) {
        return developerService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        developerService.delete(id);
    }
}
