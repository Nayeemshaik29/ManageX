package com.managex.web;

import com.managex.config.AppUser;
import com.managex.domain.Role;
import com.managex.service.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final TaskService tasks;
    private final UserService users;
    private final TeamService teams;
    private final HackathonService hackathon;

    public AdminController(TaskService tasks, UserService users, TeamService teams, HackathonService hackathon) {
        this.tasks = tasks;
        this.users = users;
        this.teams = teams;
        this.hackathon = hackathon;
    }

    @GetMapping
    String dashboard(@AuthenticationPrincipal AppUser me, Model m) {
        var members = users.byRole(Role.MEMBER);
        m.addAttribute("me", me);
        m.addAttribute("tasks", tasks.all());
        m.addAttribute("users", users.all());
        m.addAttribute("members", members);
        m.addAttribute("teams", teams.all());
        m.addAttribute("board", hackathon.leaderboard());
        return "admin";
    }

    @PostMapping("/tasks")
    String addTask(@AuthenticationPrincipal AppUser me, @RequestParam String title,
                   @RequestParam(defaultValue = "") String description,
                   @RequestParam(defaultValue = "medium") String priority,
                   @RequestParam(required = false) Integer assignedTo, @RequestParam(required = false) Integer teamId,
                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                   RedirectAttributes ra) {
        if (title.isBlank()) {
            ra.addFlashAttribute("error", "A task needs a title.");
        } else {
            tasks.create(title, description, priority, assignedTo, teamId, startDate, deadline, me.getId());
            ra.addFlashAttribute("success", "Task added.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/tasks/{id}/delete")
    String deleteTask(@PathVariable Integer id, RedirectAttributes ra) {
        tasks.delete(id);
        ra.addFlashAttribute("success", "Task deleted.");
        return "redirect:/admin";
    }

    @PostMapping("/roles")
    String assignRole(@RequestParam Integer userId, @RequestParam String newRole, RedirectAttributes ra) {
        if (users.assignRole(userId, newRole)) ra.addFlashAttribute("success", "Role updated.");
        else ra.addFlashAttribute("error", "That role change is not allowed.");
        return "redirect:/admin";
    }
}
