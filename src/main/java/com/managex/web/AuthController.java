package com.managex.web;

import com.managex.service.HackathonService;
import com.managex.service.PasswordResetService;
import com.managex.service.PasswordResetService.Result;
import com.managex.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Public pages: login, register, forgot password, leaderboard, and redirects from the old .jsp addresses. */
@Controller
public class AuthController {
    private final UserService users;
    private final PasswordResetService resets;
    private final HackathonService hackathon;

    public AuthController(UserService users, PasswordResetService resets, HackathonService hackathon) {
        this.users = users;
        this.resets = resets;
        this.hackathon = hackathon;
    }

    @GetMapping("/")
    String home() { return "redirect:/login"; }

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/register")
    String registerForm() { return "register"; }

    @PostMapping("/register")
    String register(@RequestParam String fullName, @RequestParam String username, @RequestParam String email,
                    @RequestParam(defaultValue = "") String role, @RequestParam String password) {
        if (fullName.isBlank() || username.isBlank() || !email.contains("@") || password.length() < 6) {
            return "redirect:/register?error=invalid_input";
        }
        return users.register(fullName, username, email, role, password)
                ? "redirect:/register?success=1" : "redirect:/register?error=duplicate";
    }

    @GetMapping("/forgot")
    String forgotForm() { return "forgot"; }

    @PostMapping("/forgot")
    String forgot(@RequestParam String email, HttpSession session) {
        if (!email.contains("@")) return "redirect:/forgot?error=invalid_email";
        session.setAttribute("resetEmail", email.trim().toLowerCase());
        resets.sendCode(email);
        return "redirect:/reset?sent=1";
    }

    @GetMapping("/reset")
    String resetForm(HttpSession session) {
        return session.getAttribute("resetEmail") == null ? "redirect:/forgot?error=start_again" : "reset";
    }

    @PostMapping("/reset")
    String reset(@RequestParam String otp, @RequestParam String newPassword, HttpSession session) {
        String email = (String) session.getAttribute("resetEmail");
        if (email == null) return "redirect:/forgot?error=start_again";
        Result r = resets.reset(email, otp, newPassword);
        return switch (r) {
            case OK -> { session.removeAttribute("resetEmail"); yield "redirect:/login?message=password_reset"; }
            case WRONG_CODE -> "redirect:/reset?error=wrong_code";
            case SHORT_PASSWORD -> "redirect:/reset?error=short_password";
            case EXPIRED -> "redirect:/forgot?error=code_expired";
        };
    }

    @GetMapping("/leaderboard")
    String leaderboard(Model model) {
        model.addAttribute("board", hackathon.leaderboard());
        return "leaderboard";
    }

    /** Old addresses from the Servlet/JSP version still work. */
    @GetMapping({"/login.jsp", "/index.jsp"})
    String oldLogin() { return "redirect:/login"; }
    @GetMapping("/register.jsp")
    String oldRegister() { return "redirect:/register"; }
    @GetMapping("/forgot.jsp")
    String oldForgot() { return "redirect:/forgot"; }
    @GetMapping("/reset.jsp")
    String oldReset() { return "redirect:/reset"; }
    @GetMapping("/leaderboard.jsp")
    String oldLeaderboard() { return "redirect:/leaderboard"; }
    @GetMapping("/admin-dashboard.jsp")
    String oldAdmin() { return "redirect:/admin"; }
    @GetMapping("/leader-dashboard.jsp")
    String oldLeader() { return "redirect:/leader"; }
    @GetMapping("/member-dashboard.jsp")
    String oldMember() { return "redirect:/member"; }
    @GetMapping("/judge-dashboard.jsp")
    String oldJudge() { return "redirect:/judge"; }
}
