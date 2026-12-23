package com.managex.web;

import com.managex.config.AppUser;
import com.managex.domain.*;
import com.managex.repo.UserRepository;
import com.managex.service.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leader")
public class LeaderController {
    private final TaskService tasks;
    private final TeamService teams;
    private final UserService users;
    private final UserRepository userRepo;
    private final HackathonService hackathon;

    public LeaderController(TaskService tasks, TeamService teams, UserService users, UserRepository userRepo,
                            HackathonService hackathon) {
        this.tasks = tasks;
        this.teams = teams;
        this.users = users;
        this.userRepo = userRepo;
        this.hackathon = hackathon;
    }

    /** One team with its submission and the judge reviews, for the page. */
    public record TeamCard(Team team, HackathonService.SubmissionView submission, List<Evaluation> reviews) {}

    @GetMapping
    String dashboard(@AuthenticationPrincipal AppUser me, Model m) {
        List<Team> myTeams = teams.ledBy(me.getId());
        List<Task> myTasks = tasks.forLeader(me.getId());
        long done = myTasks.stream().filter(t -> Task.COMPLETED.equals(t.getStatus())).count();
        long pending = myTasks.stream().filter(t -> Task.PENDING.equals(t.getStatus())).count();
        List<TeamCard> cards = new ArrayList<>();
        for (Team t : myTeams) {
            var sub = hackathon.forTeam(t.getId()).orElse(null);
            cards.add(new TeamCard(t, sub, sub == null ? List.of() : hackathon.reviewsFor(sub.id())));
        }
        m.addAttribute("me", me);
        m.addAttribute("teams", myTeams);
        m.addAttribute("cards", cards);
        m.addAttribute("tasks", myTasks);
        m.addAttribute("done", done);
        m.addAttribute("pending", pending);
        m.addAttribute("members", users.byRole(Role.MEMBER));
        return "leader";
    }

    @PostMapping("/teams")
    String createTeam(@AuthenticationPrincipal AppUser me, @RequestParam String teamName, RedirectAttributes ra) {
        if (teamName.isBlank()) { ra.addFlashAttribute("error", "Give the team a name."); }
        else { teams.create(teamName, me.getId()); ra.addFlashAttribute("success", "Team created."); }
        return "redirect:/leader";
    }

    @PostMapping("/teams/members")
    String addMember(@AuthenticationPrincipal AppUser me, @RequestParam Integer teamId,
                     @RequestParam Integer memberId, RedirectAttributes ra) {
        if (teams.addMember(teamId, memberId, me.getId())) ra.addFlashAttribute("success", "Member added.");
        else ra.addFlashAttribute("error", "Could not add that member.");
        return "redirect:/leader";
    }

    @PostMapping("/tasks/{id}/priority")
    String priority(@AuthenticationPrincipal AppUser me, @PathVariable Integer id,
                    @RequestParam String priority, RedirectAttributes ra) {
        flash(ra, tasks.setPriority(id, priority, me.getId()), "Priority updated.");
        return "redirect:/leader";
    }

    @PostMapping("/tasks/{id}/dates")
    String dates(@AuthenticationPrincipal AppUser me, @PathVariable Integer id,
                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline, RedirectAttributes ra) {
        flash(ra, tasks.setDates(id, startDate, deadline, me.getId()), "Dates updated.");
        return "redirect:/leader";
    }

    @PostMapping("/feedback")
    String feedback(@AuthenticationPrincipal AppUser me, @RequestParam Integer taskId,
                    @RequestParam String feedbackText, RedirectAttributes ra) {
        flash(ra, tasks.addFeedback(taskId, feedbackText, me.getId(), me.getRole()), "Feedback sent.");
        return "redirect:/leader";
    }

    @PostMapping("/submissions")
    String submit(@AuthenticationPrincipal AppUser me, @RequestParam Integer teamId, @RequestParam String title,
                  @RequestParam(defaultValue = "") String description, @RequestParam String liveUrl,
                  @RequestParam(defaultValue = "") String repoUrl, @RequestParam(defaultValue = "") String demoUrl,
                  RedirectAttributes ra) {
        boolean ok = hackathon.submit(teamId, me.getId(), title, description, liveUrl, repoUrl, demoUrl);
        if (ok) ra.addFlashAttribute("success", "Project submitted.");
        else ra.addFlashAttribute("error", "Could not save. Use your own team, add a title, and start links with https://");
        return "redirect:/leader";
    }

    private static void flash(RedirectAttributes ra, boolean ok, String message) {
        if (ok) ra.addFlashAttribute("success", message);
        else ra.addFlashAttribute("error", "That did not work. Check the task belongs to your team.");
    }
}
