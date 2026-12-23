package com.managex.web;

import com.managex.config.AppUser;
import com.managex.service.HackathonService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Judges (and the admin acting as hackathon head) score projects here. */
@Controller
@RequestMapping("/judge")
public class JudgeController {
    private final HackathonService hackathon;

    public JudgeController(HackathonService hackathon) { this.hackathon = hackathon; }

    @GetMapping
    String dashboard(@AuthenticationPrincipal AppUser me, Model m) {
        var subs = hackathon.list(me.getId());
        long mine = subs.stream().filter(HackathonService.SubmissionView::reviewedByMe).count();
        m.addAttribute("me", me);
        m.addAttribute("subs", subs);
        m.addAttribute("mine", mine);
        m.addAttribute("isAdmin", "admin".equals(me.getRole()));
        return "judge";
    }

    @PostMapping("/review")
    String review(@AuthenticationPrincipal AppUser me, @RequestParam Integer submissionId,
                  @RequestParam int innovation, @RequestParam int technical, @RequestParam int design,
                  @RequestParam int impact, @RequestParam(defaultValue = "") String comments, RedirectAttributes ra) {
        if (hackathon.review(submissionId, me.getId(), innovation, technical, design, impact, comments)) {
            ra.addFlashAttribute("success", "Your scores are saved.");
        } else {
            ra.addFlashAttribute("error", "Could not save. Every score must be a whole number from 1 to 10.");
        }
        return "redirect:/judge";
    }
}
