package com.example.softwarecompany.web;

import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.security.SessionKeys;
import com.example.softwarecompany.service.ClientService;
import com.example.softwarecompany.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.example.softwarecompany.web")
public class GlobalModelAdvice {
    private final ClientService clientService;
    private final TicketService ticketService;

    public GlobalModelAdvice(ClientService clientService, TicketService ticketService) {
        this.clientService = clientService;
        this.ticketService = ticketService;
    }

    @ModelAttribute
    public void addCommonAttributes(Model model, HttpServletRequest request) {
        String uri = request.getRequestURI();
        model.addAttribute("currentUri", uri);

        HttpSession session = request.getSession(false);
        boolean admin = session != null && Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN));
        model.addAttribute("isAdmin", admin);

        Object clientId = session == null ? null : session.getAttribute(SessionKeys.CLIENT_ID);
        if (clientId instanceof Long id) {
            try {
                model.addAttribute("currentClient", clientService.getById(id));
            } catch (EntityNotFoundException e) {
                session.removeAttribute(SessionKeys.CLIENT_ID);
            }
        }

        if (admin && uri.startsWith("/admin")) {
            model.addAttribute("openTicketCount", ticketService.countOpen());
        }
    }
}
