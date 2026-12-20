package com.example.softwarecompany.web.admin;

import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;
import com.example.softwarecompany.service.TaskService;
import com.example.softwarecompany.web.WebUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tasks")
public class AdminTaskController {
    private final TaskService taskService;

    public AdminTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) TaskStatus status, Model model) {
        model.addAttribute("tasks", taskService.findAll(status));
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/tasks";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam TaskStatus value,
                               HttpServletRequest request, RedirectAttributes redirect) {
        Task task = taskService.changeStatus(id, value);
        redirect.addFlashAttribute("success", "\"" + task.getTitle() + "\" → " + task.getStatus().getLabel());
        return "redirect:" + WebUtils.backUrl(request, "/admin/tasks");
    }
}
