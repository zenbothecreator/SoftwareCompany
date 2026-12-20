package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.DashboardStats;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.model.TicketStatus;
import com.example.softwarecompany.repository.ClientRepository;
import com.example.softwarecompany.repository.DeveloperRepository;
import com.example.softwarecompany.repository.ProjectRepository;
import com.example.softwarecompany.repository.TaskRepository;
import com.example.softwarecompany.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final DeveloperRepository developerRepository;
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TicketRepository ticketRepository;

    public DashboardService(DeveloperRepository developerRepository, ClientRepository clientRepository,
                            ProjectRepository projectRepository, TaskRepository taskRepository,
                            TicketRepository ticketRepository) {
        this.developerRepository = developerRepository;
        this.clientRepository = clientRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.ticketRepository = ticketRepository;
    }

    public DashboardStats getStats() {
        List<Developer> developers = developerRepository.findAll();
        double averageRating = developers.stream().mapToDouble(Developer::getRating).average().orElse(0);

        BigDecimal revenue = taskRepository.findByStatus(TaskStatus.DONE).stream()
                .map(Task::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal activeBudget = projectRepository.findByStatus(ProjectStatus.ACTIVE).stream()
                .map(Project::getBudget)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardStats(
                developers.size(),
                clientRepository.count(),
                projectRepository.count(),
                ticketRepository.countByStatus(TicketStatus.OPEN),
                revenue,
                activeBudget,
                Math.round(averageRating * 10) / 10.0,
                projectRepository.countByStatus(),
                taskRepository.countByStatus(),
                developerRepository.countBySpecialization());
    }
}
