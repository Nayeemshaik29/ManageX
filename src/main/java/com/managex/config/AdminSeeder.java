package com.managex.config;

import com.managex.domain.Role;
import com.managex.domain.User;
import com.managex.repo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_USER / ADMIN_PASSWORD when the database has none. */
@Component
public class AdminSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminUser;
    private final String adminPassword;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${app.admin.user:admin}") String adminUser,
                       @Value("${app.admin.password:}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminUser = adminUser;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminPassword == null || adminPassword.length() < 8) {
            log.info("ADMIN_PASSWORD not set (8+ characters needed); no admin created.");
            return;
        }
        if (users.existsByRole(Role.ADMIN)) return;
        User u = new User();
        u.setUsername(adminUser);
        u.setPassword(encoder.encode(adminPassword));
        u.setFullName("System Administrator");
        u.setRole(Role.ADMIN);
        u.setEmail(adminUser + "@managex.local");
        users.save(u);
        log.info("Admin '{}' created.", adminUser);
    }
}
