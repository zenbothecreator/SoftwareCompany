package com.example.softwarecompany.web;

import com.example.softwarecompany.dto.ClientForm;
import com.example.softwarecompany.dto.LoginForm;
import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.exception.BusinessException;
import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.security.SessionKeys;
import com.example.softwarecompany.service.AuthService;
import com.example.softwarecompany.service.ClientService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClientAuthController {
    private final AuthService authService;
    private final ClientService clientService;

    public ClientAuthController(AuthService authService, ClientService clientService) {
        this.authService = authService;
        this.clientService = clientService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionKeys.CLIENT_ID) != null) {
            return "redirect:/portal";
        }
        model.addAttribute("form", new LoginForm());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginForm form, BindingResult result,
                        HttpSession session, Model model) {
        if (result.hasErrors()) {
            return "auth/login";
        }
        try {
            Client client = authService.authenticateClient(form.getUsername(), form.getPassword());
            session.setAttribute(SessionKeys.CLIENT_ID, client.getId());
            return "redirect:/portal";
        } catch (AuthenticationException e) {
            model.addAttribute("loginError", e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new ClientForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") ClientForm form, BindingResult result,
                           HttpSession session, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            Client client = clientService.register(form);
            session.setAttribute(SessionKeys.CLIENT_ID, client.getId());
            redirect.addFlashAttribute("success", "Welcome to DevStudio, " + client.getName() + "!");
            return "redirect:/portal";
        } catch (BusinessException e) {
            model.addAttribute("formError", e.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.CLIENT_ID);
        return "redirect:/";
    }
}
