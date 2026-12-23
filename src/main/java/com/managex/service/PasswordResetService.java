package com.managex.service;

import com.managex.domain.PasswordReset;
import com.managex.repo.PasswordResetRepository;
import com.managex.repo.UserRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Forgot password: a 6-digit code by email, valid 10 minutes, locked after 5 wrong tries. */
@Service
public class PasswordResetService {
    public enum Result { OK, WRONG_CODE, EXPIRED, SHORT_PASSWORD }

    static final int MAX_ATTEMPTS = 5;
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final Duration RESEND_GAP = Duration.ofMinutes(1);
    private final SecureRandom random = new SecureRandom();
    private final PasswordResetRepository resets;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final MailService mail;

    public PasswordResetService(PasswordResetRepository resets, UserRepository users,
                                PasswordEncoder encoder, MailService mail) {
        this.resets = resets;
        this.users = users;
        this.encoder = encoder;
        this.mail = mail;
    }

    /** Always behaves the same for the caller, so nobody can learn which emails have accounts. */
    @Transactional
    public void sendCode(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();
        if (users.findByEmailIgnoreCase(email).isEmpty()) return;
        var existing = resets.findById(email);
        if (existing.isPresent()
                && existing.get().getExpiresAt().minus(TTL).plus(RESEND_GAP).isAfter(LocalDateTime.now())) return;
        String otp = String.format("%06d", random.nextInt(1_000_000));
        resets.save(new PasswordReset(email, encoder.encode(otp), LocalDateTime.now().plus(TTL)));
        mail.send(email, "Your ManageX password reset code",
                "Your ManageX code is " + otp + ".\n\nIt works for 10 minutes. "
                + "If you did not ask for it, ignore this email and your password stays the same.");
    }

    @Transactional(noRollbackFor = RuntimeException.class)
    public Result reset(String rawEmail, String otp, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) return Result.SHORT_PASSWORD;
        String email = rawEmail.trim().toLowerCase();
        PasswordReset r = resets.findById(email).orElse(null);
        if (r == null || r.getExpiresAt().isBefore(LocalDateTime.now()) || r.getAttempts() >= MAX_ATTEMPTS) {
            return Result.EXPIRED;
        }
        if (otp == null || !encoder.matches(otp.trim(), r.getOtpHash())) {
            r.setAttempts(r.getAttempts() + 1);
            return Result.WRONG_CODE;
        }
        users.findByEmailIgnoreCase(email).ifPresent(u -> u.setPassword(encoder.encode(newPassword)));
        resets.delete(r);
        return Result.OK;
    }
}
