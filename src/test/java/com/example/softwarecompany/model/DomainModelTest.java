package com.example.softwarecompany.model;

import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainModelTest {
    private Developer developer(long id, String name, double rating, int rate) {
        return new Developer(id, name, name.split(" ")[0].toLowerCase() + "@devstudio.kg",
                Specialization.BACKEND, 3, rating, BigDecimal.valueOf(rate), "Java");
    }

    private Project project(int budget) {
        Client client = new Client(1L, "Aibek Mamatov", "aibek@tezpay.kg", "TezPay", null);
        Project project = new Project(1L, "Gateway", "", client, BigDecimal.valueOf(budget), LocalDate.now().plusMonths(1));
        project.changeStatus(ProjectStatus.ACTIVE);
        return project;
    }

    @Test
    void equalsAndHashCodeAreBasedOnId() {
        Developer a = developer(1, "Aigul Sadykova", 4.8, 35);
        Developer sameId = developer(1, "Other Name", 3.0, 10);
        Developer other = developer(2, "Aigul Sadykova", 4.8, 35);

        assertEquals(a, sameId);
        assertEquals(a.hashCode(), sameId.hashCode());
        assertNotEquals(a, other);

        Set<Developer> set = new HashSet<>(List.of(a, sameId, other));
        assertEquals(2, set.size());
    }

    @Test
    void developerAndClientWithSameIdAreNotEqual() {
        Developer developer = developer(1, "Aigul Sadykova", 4.8, 35);
        Client client = new Client(1L, "Aigul Sadykova", "aigul@devstudio.kg", null, null);
        assertNotEquals(developer, client);
        assertEquals("Developer", developer.getRole());
        assertEquals("Client", client.getRole());
    }

    @Test
    void settersValidateInput() {
        Developer d = developer(1, "Aigul Sadykova", 4.8, 35);
        assertThrows(ValidationException.class, () -> d.setRating(5.5));
        assertThrows(ValidationException.class, () -> d.setHourlyRate(BigDecimal.ZERO));
        assertThrows(ValidationException.class, () -> d.setEmail("not-an-email"));
        assertThrows(ValidationException.class, () -> d.setName("  "));
    }

    @Test
    void comparatorsSortDevelopers() {
        List<Developer> list = new ArrayList<>(List.of(
                developer(1, "Bakyt Asanov", 4.2, 20),
                developer(2, "Aigul Sadykova", 4.8, 35),
                developer(3, "Elnura Osmonova", 4.6, 18)));

        list.sort(null); // natural order = by name
        assertEquals("Aigul Sadykova", list.getFirst().getName());

        list.sort(Developer.BY_RATING);
        assertEquals("Aigul Sadykova", list.getFirst().getName());

        list.sort(Developer.BY_RATE);
        assertEquals("Elnura Osmonova", list.getFirst().getName());
    }

    @Test
    void taskCostIsHoursTimesRate() {
        Task task = Task.create(project(1000), developer(1, "Aigul Sadykova", 4.8, 35), "API", "", 10);
        assertEquals(0, BigDecimal.valueOf(350).compareTo(task.getCost()));
    }

    @Test
    void taskStatusTransitionsAreEnforced() {
        Task task = Task.create(project(1000), developer(1, "Aigul Sadykova", 4.8, 35), "API", "", 2);
        assertThrows(InvalidOperationException.class, () -> task.changeStatus(TaskStatus.DONE));
        task.changeStatus(TaskStatus.IN_PROGRESS);
        task.changeStatus(TaskStatus.DONE);
        assertThrows(InvalidOperationException.class, () -> task.changeStatus(TaskStatus.CANCELLED));
    }

    @Test
    void projectCalculatesProgressAndBudget() {
        Project project = project(1000);
        Developer dev = developer(1, "Aigul Sadykova", 4.8, 10);
        Task done = Task.create(project, dev, "A", "", 20);
        done.changeStatus(TaskStatus.IN_PROGRESS);
        done.changeStatus(TaskStatus.DONE);
        project.addTask(done);
        project.addTask(Task.create(project, dev, "B", "", 30));

        assertEquals(50, project.getProgress());
        assertEquals(0, BigDecimal.valueOf(500).compareTo(project.getCommittedCost()));
        assertEquals(0, BigDecimal.valueOf(200).compareTo(project.getSpentCost()));
        assertTrue(project.canAfford(BigDecimal.valueOf(500)));
        assertFalse(project.canAfford(BigDecimal.valueOf(501)));
    }

    @Test
    void closedProjectCannotBeReopened() {
        Project project = project(1000);
        project.changeStatus(ProjectStatus.COMPLETED);
        assertThrows(InvalidOperationException.class, () -> project.changeStatus(ProjectStatus.ACTIVE));
    }

    @Test
    void ticketsArePolledByPriorityThenAge() {
        Project project = project(1000);
        Ticket normal = new Ticket(1L, project, "Normal", "", Specialization.BACKEND, Priority.NORMAL);
        Ticket critical = new Ticket(2L, project, "Critical", "", Specialization.BACKEND, Priority.CRITICAL);
        Ticket highOld = new Ticket(3L, project, "High old", "", Specialization.BACKEND, Priority.HIGH);
        Ticket highNew = new Ticket(4L, project, "High new", "", Specialization.BACKEND, Priority.HIGH);
        highOld.setCreatedAt(java.time.LocalDateTime.now().minusDays(2));
        highNew.setCreatedAt(java.time.LocalDateTime.now());

        PriorityQueue<Ticket> queue = new PriorityQueue<>(List.of(normal, highNew, critical, highOld));
        assertEquals(critical, queue.poll());
        assertEquals(highOld, queue.poll());
        assertEquals(highNew, queue.poll());
        assertEquals(normal, queue.poll());
    }

    @Test
    void seniorityDependsOnExperience() {
        assertEquals(SeniorityLevel.JUNIOR, SeniorityLevel.fromExperience(1));
        assertEquals(SeniorityLevel.MIDDLE, SeniorityLevel.fromExperience(3));
        assertEquals(SeniorityLevel.SENIOR, SeniorityLevel.fromExperience(7));
        assertEquals(SeniorityLevel.LEAD, SeniorityLevel.fromExperience(9));
    }
}
