package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.ProjectForm;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.repository.DeveloperRepository;
import com.example.softwarecompany.repository.ProjectRepository;
import com.example.softwarecompany.repository.TaskRepository;
import com.example.softwarecompany.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;
    private final TicketRepository ticketRepository;
    private final ClientService clientService;

    public ProjectService(ProjectRepository projectRepository, DeveloperRepository developerRepository,
                          TaskRepository taskRepository, TicketRepository ticketRepository,
                          ClientService clientService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.taskRepository = taskRepository;
        this.ticketRepository = ticketRepository;
        this.clientService = clientService;
    }

    public List<Project> findAll(ProjectStatus status) {
        List<Project> projects = status == null ? projectRepository.findAll() : projectRepository.findByStatus(status);
        projects.forEach(this::loadDetails);
        return projects;
    }

    public List<Project> findForClient(Long clientId) {
        List<Project> projects = projectRepository.findByClientId(clientId);
        projects.forEach(this::loadDetails);
        return projects;
    }

    public List<Project> findForDeveloper(Long developerId) {
        return projectRepository.findByDeveloperId(developerId);
    }

    public Project getDetails(Long id) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Project", id));
        loadDetails(project);
        return project;
    }

    public Project getDetailsForClient(Long id, Long clientId) {
        Project project = getDetails(id);
        if (!Objects.equals(project.getClient().getId(), clientId)) {
            throw new EntityNotFoundException("Project", id);
        }
        return project;
    }

    public List<Developer> findAvailableDevelopers(Project project) {
        return developerRepository.findAll().stream()
                .filter(d -> !project.hasMember(d.getId()))
                .sorted(Developer.BY_SPECIALIZATION_THEN_RATING)
                .toList();
    }

    private void loadDetails(Project project) {
        developerRepository.findByProjectId(project.getId()).forEach(project::addMember);
        taskRepository.findByProjectId(project.getId()).forEach(project::addTask);
    }

    @Transactional
    public Project request(Long clientId, ProjectForm form) {
        Client client = clientService.getById(clientId);
        Project project = new Project(null, form.getName(), form.getDescription(), client,
                form.getBudget(), form.getDeadline());
        return projectRepository.save(project);
    }

    @Transactional
    public Project create(ProjectForm form) {
        if (form.getClientId() == null) {
            throw new ValidationException("Choose a client for the project");
        }
        Project project = request(form.getClientId(), form);
        project.changeStatus(ProjectStatus.ACTIVE);
        return projectRepository.save(project);
    }

    @Transactional
    public Project update(Long id, ProjectForm form) {
        Project project = getDetails(id);
        if (project.getStatus().isClosed()) {
            throw new InvalidOperationException("A " + project.getStatus().getLabel().toLowerCase()
                    + " project cannot be edited");
        }
        if (form.getBudget() != null && form.getBudget().compareTo(project.getCommittedCost()) < 0) {
            throw new InvalidOperationException("Budget cannot be lower than the cost already committed to tasks ($"
                    + project.getCommittedCost() + ")");
        }
        project.setName(form.getName());
        project.setDescription(form.getDescription());
        project.setBudget(form.getBudget());
        project.setDeadline(form.getDeadline());
        return projectRepository.save(project);
    }

    @Transactional
    public Project changeStatus(Long id, ProjectStatus next) {
        Project project = getDetails(id);
        if (next == ProjectStatus.COMPLETED && project.hasActiveTasks()) {
            throw new InvalidOperationException("Project still has unfinished tasks. Complete or cancel them first.");
        }
        project.changeStatus(next);
        if (next == ProjectStatus.CANCELLED) {
            for (Task task : project.getTasks()) {
                if (task.isActive()) {
                    task.changeStatus(TaskStatus.CANCELLED);
                    taskRepository.save(task);
                }
            }
            for (Ticket ticket : ticketRepository.findByProjectId(id)) {
                if (ticket.isOpen()) {
                    ticket.reject();
                    ticketRepository.save(ticket);
                }
            }
        }
        return projectRepository.save(project);
    }

    @Transactional
    public Project cancelByClient(Long id, Long clientId) {
        Project project = getDetailsForClient(id, clientId);
        if (project.getStatus() != ProjectStatus.PENDING) {
            throw new InvalidOperationException("Only a pending request can be withdrawn. Contact the studio to stop active work.");
        }
        return changeStatus(id, ProjectStatus.CANCELLED);
    }

    @Transactional
    public void addMember(Long projectId, Long developerId) {
        Project project = getDetails(projectId);
        if (project.getStatus().isClosed()) {
            throw new InvalidOperationException("Cannot change the team of a closed project");
        }
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer", developerId));
        if (project.hasMember(developerId)) {
            throw new DuplicateEntityException(developer.getName() + " is already in the team");
        }
        projectRepository.addMember(projectId, developerId);
    }

    @Transactional
    public void ensureMember(Project project, Developer developer) {
        if (!project.hasMember(developer.getId())) {
            projectRepository.addMember(project.getId(), developer.getId());
            project.addMember(developer);
        }
    }

    @Transactional
    public void removeMember(Long projectId, Long developerId) {
        Project project = getDetails(projectId);
        if (!project.hasMember(developerId)) {
            throw new EntityNotFoundException("Team member", developerId);
        }
        int active = taskRepository.countActiveByDeveloperAndProject(developerId, projectId);
        if (active > 0) {
            throw new InvalidOperationException("The developer has " + active
                    + " unfinished task(s) in this project. Reassign or cancel them first.");
        }
        projectRepository.removeMember(projectId, developerId);
    }

    @Transactional
    public void delete(Long id) {
        Project project = getDetails(id);
        if (project.getStatus() == ProjectStatus.ACTIVE) {
            throw new InvalidOperationException("An active project cannot be deleted. Cancel or complete it first.");
        }
        projectRepository.deleteById(id);
    }
}
