package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.TaskForm;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final DeveloperService developerService;

    public TaskService(TaskRepository taskRepository, ProjectService projectService,
                       DeveloperService developerService) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.developerService = developerService;
    }

    public List<Task> findAll(TaskStatus status) {
        return status == null ? taskRepository.findAll() : taskRepository.findByStatus(status);
    }

    public Task getById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Task", id));
    }

    public List<Task> findByDeveloper(Long developerId) {
        developerService.getById(developerId);
        return taskRepository.findByDeveloperId(developerId);
    }

    @Transactional
    public Task assign(Long projectId, TaskForm form) {
        Project project = projectService.getDetails(projectId);
        if (project.getStatus() != ProjectStatus.ACTIVE) {
            throw new InvalidOperationException("Tasks can only be assigned in a project that is in progress (current: "
                    + project.getStatus().getLabel() + ")");
        }

        Developer developer = developerService.getById(form.getDeveloperId());
        int active = taskRepository.countActiveByDeveloperId(developer.getId());
        int capacity = developerService.getCapacity();
        if (active >= capacity) {
            throw new InvalidOperationException(developer.getName() + " already has " + active
                    + " active tasks (limit is " + capacity + ")");
        }

        Task task = Task.create(project, developer, form.getTitle(), form.getDescription(), form.getEstimatedHours());
        if (!project.canAfford(task.getCost())) {
            throw new InvalidOperationException("Task cost $" + task.getCost()
                    + " exceeds the remaining project budget $" + project.getRemainingBudget());
        }

        projectService.ensureMember(project, developer);
        return taskRepository.save(task);
    }

    @Transactional
    public Task changeStatus(Long taskId, TaskStatus next) {
        Task task = getById(taskId);
        if (task.getProject().getStatus() != ProjectStatus.ACTIVE && next != TaskStatus.CANCELLED) {
            throw new InvalidOperationException("The project is not in progress");
        }
        task.changeStatus(next);
        return taskRepository.save(task);
    }
}
