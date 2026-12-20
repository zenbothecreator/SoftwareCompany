package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.TaskForm;
import com.example.softwarecompany.dto.TicketForm;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.model.TicketStatus;
import com.example.softwarecompany.repository.DeveloperRepository;
import com.example.softwarecompany.repository.TaskRepository;
import com.example.softwarecompany.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

@Service
@Transactional(readOnly = true)
public class TicketService {
    private final TicketRepository ticketRepository;
    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final TaskService taskService;
    private final DeveloperService developerService;

    public TicketService(TicketRepository ticketRepository, DeveloperRepository developerRepository,
                         TaskRepository taskRepository, ProjectService projectService,
                         TaskService taskService, DeveloperService developerService) {
        this.ticketRepository = ticketRepository;
        this.developerRepository = developerRepository;
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.taskService = taskService;
        this.developerService = developerService;
    }

    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    public List<Ticket> findForClient(Long clientId) {
        return ticketRepository.findByClientId(clientId);
    }

    public List<Ticket> findForProject(Long projectId) {
        return ticketRepository.findByProjectId(projectId);
    }

    public Ticket getById(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ticket", id));
    }

    public List<Ticket> getQueue() {
        PriorityQueue<Ticket> queue = new PriorityQueue<>(ticketRepository.findByStatus(TicketStatus.OPEN));
        List<Ticket> ordered = new ArrayList<>(queue.size());
        while (!queue.isEmpty()) {
            ordered.add(queue.poll());
        }
        return ordered;
    }

    public long countOpen() {
        return ticketRepository.countByStatus(TicketStatus.OPEN);
    }

    @Transactional
    public Ticket submit(Long clientId, Long projectId, TicketForm form) {
        Project project = projectService.getDetailsForClient(projectId, clientId);
        if (project.getStatus().isClosed()) {
            throw new InvalidOperationException("Tickets cannot be submitted for a "
                    + project.getStatus().getLabel().toLowerCase() + " project");
        }
        Ticket ticket = new Ticket(null, project, form.getTitle(), form.getDescription(),
                form.getSpecialization(), form.getPriority());
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Task processNext(int estimatedHours) {
        List<Ticket> queue = getQueue();
        if (queue.isEmpty()) {
            throw new InvalidOperationException("The ticket queue is empty");
        }
        Ticket next = queue.stream()
                .filter(t -> t.getProject().getStatus() == ProjectStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new InvalidOperationException(
                        "All open tickets belong to projects awaiting approval. Approve a project first."));
        return assign(next.getId(), null, estimatedHours);
    }

    @Transactional
    public Task assign(Long ticketId, Long developerId, int estimatedHours) {
        Ticket ticket = getById(ticketId);
        if (!ticket.isOpen()) {
            throw new InvalidOperationException("Ticket #" + ticketId + " is already " + ticket.getStatus().getLabel().toLowerCase());
        }
        Project project = projectService.getDetails(ticket.getProjectId());
        if (project.getStatus() != ProjectStatus.ACTIVE) {
            throw new InvalidOperationException("Project \"" + project.getName() + "\" is "
                    + project.getStatus().getLabel().toLowerCase() + ". Approve it before processing its tickets.");
        }
        Developer developer = developerId != null
                ? developerService.getById(developerId)
                : pickDeveloper(ticket.getSpecialization(), project);

        TaskForm form = new TaskForm();
        form.setDeveloperId(developer.getId());
        form.setTitle(ticket.getTitle());
        form.setDescription("[Ticket #" + ticket.getId() + ", " + ticket.getPriority().getLabel() + "] "
                + ticket.getDescription());
        form.setEstimatedHours(estimatedHours);
        Task task = taskService.assign(project.getId(), form);

        ticket.markAssigned(task.getId());
        ticketRepository.save(ticket);
        return task;
    }

    @Transactional
    public Ticket reject(Long ticketId) {
        Ticket ticket = getById(ticketId);
        ticket.reject();
        return ticketRepository.save(ticket);
    }

    Developer pickDeveloper(Specialization specialization, Project project) {
        Map<Long, Integer> load = taskRepository.countActiveGroupedByDeveloper();
        int capacity = developerService.getCapacity();
        Comparator<Developer> best = Comparator
                .comparing((Developer d) -> !project.hasMember(d.getId()))
                .thenComparing(d -> load.getOrDefault(d.getId(), 0))
                .thenComparing(Developer.BY_RATING);
        return developerRepository.findBySpecialization(specialization).stream()
                .filter(d -> load.getOrDefault(d.getId(), 0) < capacity)
                .min(best)
                .orElseThrow(() -> new InvalidOperationException("No " + specialization.getLabel()
                        + " developer is available right now: everyone is at full capacity"));
    }
}
