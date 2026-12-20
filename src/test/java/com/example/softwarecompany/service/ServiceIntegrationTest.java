package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.ClientForm;
import com.example.softwarecompany.dto.DeveloperForm;
import com.example.softwarecompany.dto.ProjectForm;
import com.example.softwarecompany.dto.TaskForm;
import com.example.softwarecompany.dto.TicketForm;
import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Priority;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.model.TicketStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ServiceIntegrationTest {
    @Autowired DeveloperService developerService;
    @Autowired ClientService clientService;
    @Autowired ProjectService projectService;
    @Autowired TaskService taskService;
    @Autowired TicketService ticketService;

    private TaskForm task(long developerId, int hours) {
        TaskForm form = new TaskForm();
        form.setDeveloperId(developerId);
        form.setTitle("Test task");
        form.setEstimatedHours(hours);
        return form;
    }

    @Test
    void seedDataIsLoaded() {
        assertEquals(8, developerService.findAll().size());
        assertEquals(5, clientService.findAll().size());
        Project bank = projectService.getDetails(1L);
        assertEquals("Mobile Banking App", bank.getName());
        assertEquals(5, bank.getTeam().size());
        assertEquals(4, bank.getTasks().size());
    }

    @Test
    void developerCrud() {
        DeveloperForm form = new DeveloperForm();
        form.setName("Test Developer");
        form.setEmail("test.dev@devstudio.kg");
        form.setSpecialization(Specialization.QA);
        form.setExperience(2);
        form.setRating(4.0);
        form.setHourlyRate(BigDecimal.valueOf(12));

        Developer created = developerService.create(form);
        assertNotNull(created.getId());

        form.setRating(4.5);
        assertEquals(4.5, developerService.update(created.getId(), form).getRating());

        developerService.delete(created.getId());
        assertThrows(EntityNotFoundException.class, () -> developerService.getById(created.getId()));
    }

    @Test
    void duplicateEmailIsRejected() {
        DeveloperForm form = DeveloperForm.from(developerService.getById(1L));
        assertThrows(DuplicateEntityException.class, () -> developerService.create(form));
    }

    @Test
    void developerWithActiveTasksCannotBeDeleted() {
        assertThrows(InvalidOperationException.class, () -> developerService.delete(7L));
    }

    @Test
    void clientRegistersAndLogsIn() {
        ClientForm form = new ClientForm();
        form.setName("New Client");
        form.setEmail("new@client.kg");
        form.setPassword("secret1");
        Client client = clientService.register(form);

        assertEquals(client, clientService.authenticate("NEW@client.kg", "secret1"));
        assertThrows(AuthenticationException.class, () -> clientService.authenticate("new@client.kg", "wrong"));
    }

    @Test
    void projectRequestNeedsApprovalBeforeTasks() {
        ProjectForm form = new ProjectForm();
        form.setName("Test project");
        form.setBudget(BigDecimal.valueOf(1000));
        form.setDeadline(LocalDate.now().plusMonths(2));
        Project project = projectService.request(1L, form);
        assertEquals(ProjectStatus.PENDING, project.getStatus());

        assertThrows(InvalidOperationException.class, () -> taskService.assign(project.getId(), task(3, 5)));

        projectService.changeStatus(project.getId(), ProjectStatus.ACTIVE);
        Task created = taskService.assign(project.getId(), task(3, 5));
        assertEquals(0, BigDecimal.valueOf(100).compareTo(created.getCost()));
        assertTrue(projectService.getDetails(project.getId()).hasMember(3L), "developer joins the team automatically");
    }

    @Test
    void taskCannotExceedBudget() {
        assertThrows(InvalidOperationException.class, () -> taskService.assign(2L, task(5, 300)));
    }

    @Test
    void developerCannotExceedCapacity() {
        for (int i = 0; i < 3; i++) {
            taskService.assign(5L, task(8, 1)); // Kanat already has 1 active task, limit is 4
        }
        assertThrows(InvalidOperationException.class, () -> taskService.assign(5L, task(8, 1)));
    }

    @Test
    void projectWithOpenTasksCannotBeCompleted() {
        assertThrows(InvalidOperationException.class, () -> projectService.changeStatus(1L, ProjectStatus.COMPLETED));
    }

    @Test
    void clientCannotSeeForeignProject() {
        assertThrows(EntityNotFoundException.class, () -> projectService.getDetailsForClient(1L, 1L));
    }

    @Test
    void ticketQueueIsOrderedByPriority() {
        List<Ticket> queue = ticketService.getQueue();
        assertEquals(Priority.CRITICAL, queue.getFirst().getPriority());
        for (int i = 1; i < queue.size(); i++) {
            assertTrue(queue.get(i - 1).getPriority().compareTo(queue.get(i).getPriority()) <= 0);
        }
    }

    @Test
    void processNextAssignsMostUrgentTicketToBackendDeveloper() {
        Task task = ticketService.processNext(4);
        assertEquals("Login is down on Android 15", task.getTitle());
        assertEquals(Specialization.BACKEND, task.getDeveloper().getSpecialization());
        assertEquals(TicketStatus.ASSIGNED, ticketService.getById(1L).getStatus());
        assertEquals(task.getId(), ticketService.getById(1L).getTaskId());
    }

    @Test
    void clientSubmitsTicketOnlyForOwnProject() {
        TicketForm form = new TicketForm();
        form.setTitle("Dark mode");
        form.setPriority(Priority.LOW);
        form.setSpecialization(Specialization.FRONTEND);

        Ticket ticket = ticketService.submit(2L, 1L, form);
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertThrows(EntityNotFoundException.class, () -> ticketService.submit(1L, 1L, form));
    }

    @Test
    void cancellingProjectCancelsTasksAndRejectsTickets() {
        projectService.changeStatus(1L, ProjectStatus.CANCELLED);
        Project project = projectService.getDetails(1L);
        assertTrue(project.getTasks().stream().noneMatch(Task::isActive));
        assertTrue(ticketService.findForProject(1L).stream().noneMatch(Ticket::isOpen));
    }
}
