package com.example.softwarecompany.web;

import com.example.softwarecompany.dto.ProjectForm;
import com.example.softwarecompany.dto.TicketForm;
import com.example.softwarecompany.model.Priority;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.model.TicketStatus;
import com.example.softwarecompany.security.SessionKeys;
import com.example.softwarecompany.service.ProjectService;
import com.example.softwarecompany.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/portal")
public class PortalController {
    private final ProjectService projectService;
    private final TicketService ticketService;

    public PortalController(ProjectService projectService, TicketService ticketService) {
        this.projectService = projectService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String dashboard(@SessionAttribute(SessionKeys.CLIENT_ID) Long clientId, Model model) {
        List<Project> projects = projectService.findForClient(clientId);
        List<Ticket> tickets = ticketService.findForClient(clientId);
        model.addAttribute("projects", projects);
        model.addAttribute("tickets", tickets);
        model.addAttribute("activeCount", projects.stream().filter(p -> p.getStatus() == ProjectStatus.ACTIVE).count());
        model.addAttribute("openTickets", tickets.stream().filter(t -> t.getStatus() == TicketStatus.OPEN).count());
        model.addAttribute("totalSpent", projects.stream().map(Project::getSpentCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return "portal/dashboard";
    }

    @GetMapping("/projects/new")
    public String newProject(Model model) {
        model.addAttribute("form", new ProjectForm());
        return "portal/project-form";
    }

    @PostMapping("/projects")
    public String requestProject(@SessionAttribute(SessionKeys.CLIENT_ID) Long clientId,
                                 @Valid @ModelAttribute("form") ProjectForm form, BindingResult result,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "portal/project-form";
        }
        Project project = projectService.request(clientId, form);
        redirect.addFlashAttribute("success", "Your request \"" + project.getName()
                + "\" was sent. Our manager will review it shortly.");
        return "redirect:/portal/projects/" + project.getId();
    }

    @GetMapping("/projects/{id}")
    public String project(@SessionAttribute(SessionKeys.CLIENT_ID) Long clientId, @PathVariable Long id,
                          Model model) {
        if (!model.containsAttribute("ticketForm")) {
            model.addAttribute("ticketForm", new TicketForm());
        }
        fillProjectPage(model, id, clientId);
        return "portal/project";
    }

    @PostMapping("/projects/{id}/tickets")
    public String submitTicket(@SessionAttribute(SessionKeys.CLIENT_ID) Long clientId, @PathVariable Long id,
                               @Valid @ModelAttribute("ticketForm") TicketForm form, BindingResult result,
                               Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillProjectPage(model, id, clientId);
            return "portal/project";
        }
        Ticket ticket = ticketService.submit(clientId, id, form);
        redirect.addFlashAttribute("success", "Ticket #" + ticket.getId() + " submitted with "
                + ticket.getPriority().getLabel().toLowerCase() + " priority.");
        return "redirect:/portal/projects/" + id + "#tickets";
    }

    @PostMapping("/projects/{id}/cancel")
    public String cancel(@SessionAttribute(SessionKeys.CLIENT_ID) Long clientId, @PathVariable Long id,
                         RedirectAttributes redirect) {
        projectService.cancelByClient(id, clientId);
        redirect.addFlashAttribute("success", "The project request was withdrawn.");
        return "redirect:/portal";
    }

    private void fillProjectPage(Model model, Long projectId, Long clientId) {
        model.addAttribute("project", projectService.getDetailsForClient(projectId, clientId));
        model.addAttribute("tickets", ticketService.findForProject(projectId));
        model.addAttribute("specializations", Specialization.values());
        model.addAttribute("priorities", Priority.values());
    }
}
