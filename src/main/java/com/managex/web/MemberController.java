package com.managex.web;

import com.managex.config.AppUser;
import com.managex.domain.Task;
import com.managex.repo.UserRepository;
import com.managex.service.TaskService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/member")
public class MemberController {
    private final TaskService tasks;
    private final UserRepository users;

    public MemberController(TaskService tasks, UserRepository users) {
        this.tasks = tasks;
        this.users = users;
    }

    @GetMapping
    String dashboard(@AuthenticationPrincipal AppUser me, Model m) {
        List<Task> mine = tasks.forMember(me.getId());
        m.addAttribute("me", me);
        m.addAttribute("tasks", mine);
        m.addAttribute("total", mine.size());
        m.addAttribute("done", mine.stream().filter(t -> Task.COMPLETED.equals(t.getStatus())).count());
        m.addAttribute("progress", mine.stream().filter(t -> Task.IN_PROGRESS.equals(t.getStatus())).count());
        m.addAttribute("pending", mine.stream().filter(t -> Task.PENDING.equals(t.getStatus())).count());
        m.addAttribute("feedback", tasks.recentFeedbackFor(me.getId()));
        return "member";
    }

    @PostMapping("/tasks/{id}/complete")
    String complete(@AuthenticationPrincipal AppUser me, @PathVariable Integer id, RedirectAttributes ra) {
        if (tasks.complete(id, me.getId())) ra.addFlashAttribute("success", "Marked complete.");
        else ra.addFlashAttribute("error", "You can only complete tasks assigned to you.");
        return "redirect:/member";
    }

    @PostMapping("/feedback")
    String feedback(@AuthenticationPrincipal AppUser me, @RequestParam Integer taskId,
                    @RequestParam String feedbackText, RedirectAttributes ra) {
        if (tasks.addFeedback(taskId, feedbackText, me.getId(), me.getRole())) ra.addFlashAttribute("success", "Feedback sent.");
        else ra.addFlashAttribute("error", "That did not work. Pick one of your tasks and write something.");
        return "redirect:/member";
    }
}
