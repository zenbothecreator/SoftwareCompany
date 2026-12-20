package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {
    private final TicketService ticketService;
    private final DeveloperService developerService;

    public AdminTicketController(TicketService ticketService, DeveloperService developerService) {
        this.ticketService = ticketService;
        this.developerService = developerService;
    }

    @GetMapping
    public String queue(Model model) {
        Map<Specialization, List<Developer>> developersBySpecialization = developerService.findAll().stream()
                .collect(Collectors.groupingBy(Developer::getSpecialization));
        model.addAttribute("queue", ticketService.getQueue());
        model.addAttribute("history", ticketService.findAll().stream().filter(t -> !t.isOpen()).toList());
        model.addAttribute("developersBySpecialization", developersBySpecialization);
        return "admin/tickets";
    }

    @PostMapping("/process-next")
    public String processNext(@RequestParam(defaultValue = "8") int hours, RedirectAttributes redirect) {
        Task task = ticketService.processNext(hours);
        redirect.addFlashAttribute("success", "Next ticket assigned: \"" + task.getTitle() + "\" → "
                + task.getDeveloper().getName() + " (" + task.getProjectName() + ")");
        return "redirect:/admin/tickets";
    }

    @PostMapping("/{id}/assign")
    public String assign(@PathVariable Long id,
                         @RequestParam(required = false) Long developerId,
                         @RequestParam(defaultValue = "8") int hours,
                         RedirectAttributes redirect) {
        Task task = ticketService.assign(id, developerId, hours);
        redirect.addFlashAttribute("success", "Ticket #" + id + " → task for " + task.getDeveloper().getName());
        return "redirect:/admin/tickets";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirect) {
        Ticket ticket = ticketService.reject(id);
        redirect.addFlashAttribute("success", "Ticket #" + ticket.getId() + " rejected");
        return "redirect:/admin/tickets";
    }
}
