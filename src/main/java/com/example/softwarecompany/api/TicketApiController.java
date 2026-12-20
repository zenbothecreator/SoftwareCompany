package com.example.softwarecompany.api;

import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.service.TicketService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketApiController {
    private final TicketService ticketService;

    public TicketApiController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<Ticket> list() {
        return ticketService.findAll();
    }

    @GetMapping("/queue")
    public List<Ticket> queue() {
        return ticketService.getQueue();
    }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable Long id) {
        return ticketService.getById(id);
    }

    @PostMapping("/process-next")
    public Task processNext(@RequestParam(defaultValue = "8") int hours) {
        return ticketService.processNext(hours);
    }

    @PostMapping("/{id}/assign")
    public Task assign(@PathVariable Long id,
                       @RequestParam(required = false) Long developerId,
                       @RequestParam(defaultValue = "8") int hours) {
        return ticketService.assign(id, developerId, hours);
    }

    @PostMapping("/{id}/reject")
    public Ticket reject(@PathVariable Long id) {
        return ticketService.reject(id);
    }
}
