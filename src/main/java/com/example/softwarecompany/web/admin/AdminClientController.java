package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.dto.ClientForm;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.ValidationException;
import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.service.ClientService;
import com.example.softwarecompany.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/clients")
public class AdminClientController {
    private final ClientService clientService;
    private final ProjectService projectService;

    public AdminClientController(ClientService clientService, ProjectService projectService) {
        this.clientService = clientService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(Model model) {
        Map<Long, List<Project>> projectsByClient = projectService.findAll(null).stream()
                .collect(Collectors.groupingBy(p -> p.getClient().getId()));
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("projectsByClient", projectsByClient);
        return "admin/clients";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(model, new ClientForm(), null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ClientForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, null);
        }
        try {
            Client client = clientService.register(form);
            redirect.addFlashAttribute("success", "Client " + client.getDisplayCompany() + " created");
            return "redirect:/admin/clients";
        } catch (DuplicateEntityException | ValidationException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(model, ClientForm.from(clientService.getById(id)), id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ClientForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, id);
        }
        try {
            Client client = clientService.update(id, form);
            redirect.addFlashAttribute("success", "Client " + client.getDisplayCompany() + " updated");
            return "redirect:/admin/clients";
        } catch (DuplicateEntityException | ValidationException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        String name = clientService.getById(id).getDisplayCompany();
        clientService.delete(id);
        redirect.addFlashAttribute("success", "Client " + name + " and all their data were deleted");
        return "redirect:/admin/clients";
    }

    private String showForm(Model model, ClientForm form, Long id) {
        model.addAttribute("form", form);
        model.addAttribute("clientId", id);
        return "admin/client-form";
    }
}
