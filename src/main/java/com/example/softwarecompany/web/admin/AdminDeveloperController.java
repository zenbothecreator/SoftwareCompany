package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.dto.DeveloperForm;
import com.example.softwarecompany.dto.DeveloperWorkload;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.ValidationException;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.service.DeveloperService;
import com.example.softwarecompany.service.ProjectService;
import com.example.softwarecompany.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/developers")
public class AdminDeveloperController {
    private final DeveloperService developerService;
    private final TaskService taskService;
    private final ProjectService projectService;

    public AdminDeveloperController(DeveloperService developerService, TaskService taskService,
                                    ProjectService projectService) {
        this.developerService = developerService;
        this.taskService = taskService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Specialization specialization,
                       @RequestParam(defaultValue = "name") String sort,
                       Model model) {
        Map<Long, DeveloperWorkload> workloads = developerService.getWorkloads().stream()
                .collect(Collectors.toMap(w -> w.developer().getId(), Function.identity()));
        model.addAttribute("developers", developerService.search(q, specialization, sort));
        model.addAttribute("workloads", workloads);
        model.addAttribute("specializations", Specialization.values());
        model.addAttribute("q", q);
        model.addAttribute("selectedSpecialization", specialization);
        model.addAttribute("sort", sort);
        return "admin/developers";
    }

    @GetMapping("/{id}")
    public String profile(@PathVariable Long id, Model model) {
        model.addAttribute("workload", developerService.getWorkload(id));
        model.addAttribute("developer", developerService.getById(id));
        model.addAttribute("tasks", taskService.findByDeveloper(id));
        model.addAttribute("projects", projectService.findForDeveloper(id));
        return "admin/developer";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(model, new DeveloperForm(), null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") DeveloperForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, null);
        }
        try {
            Developer developer = developerService.create(form);
            redirect.addFlashAttribute("success", developer.getName() + " joined the team");
            return "redirect:/admin/developers";
        } catch (DuplicateEntityException | ValidationException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(model, DeveloperForm.from(developerService.getById(id)), id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") DeveloperForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, form, id);
        }
        try {
            Developer developer = developerService.update(id, form);
            redirect.addFlashAttribute("success", "Profile of " + developer.getName() + " updated");
            return "redirect:/admin/developers/" + id;
        } catch (DuplicateEntityException | ValidationException e) {
            model.addAttribute("formError", e.getMessage());
            return showForm(model, form, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        String name = developerService.getById(id).getName();
        developerService.delete(id);
        redirect.addFlashAttribute("success", name + " was removed");
        return "redirect:/admin/developers";
    }

    private String showForm(Model model, DeveloperForm form, Long id) {
        model.addAttribute("form", form);
        model.addAttribute("developerId", id);
        model.addAttribute("specializations", Specialization.values());
        return "admin/developer-form";
    }
}
