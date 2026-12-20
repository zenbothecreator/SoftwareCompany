package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.dto.LoginForm;
import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.security.SessionKeys;
import com.example.softwarecompany.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminAuthController {
    private final AuthService authService;

    public AdminAuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN))) {
            return "redirect:/admin";
        }
        model.addAttribute("form", new LoginForm());
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginForm form, BindingResult result,
                        HttpSession session, Model model) {
        if (result.hasErrors()) {
            return "admin/login";
        }
        try {
            authService.authenticateAdmin(form.getUsername(), form.getPassword());
            session.setAttribute(SessionKeys.ADMIN, Boolean.TRUE);
            return "redirect:/admin";
        } catch (AuthenticationException e) {
            model.addAttribute("loginError", e.getMessage());
            return "admin/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.ADMIN);
        return "redirect:/admin/login";
    }
}
