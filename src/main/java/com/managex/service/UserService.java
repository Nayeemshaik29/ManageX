package com.managex.service;

import com.managex.domain.Role;
import com.managex.domain.User;
import com.managex.repo.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private static final Set<String> ASSIGNABLE = Set.of(Role.LEADER, Role.MEMBER, Role.JUDGE);
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /** Self-registration never creates an admin or a judge: anything but team_leader becomes team_member. */
    @Transactional
    public boolean register(String fullName, String username, String email, String role, String password) {
        if (users.existsByUsernameIgnoreCaseOrEmailIgnoreCase(username, email)) return false;
        User u = new User();
        u.setFullName(fullName.trim());
        u.setUsername(username.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setRole(Role.LEADER.equals(role) ? Role.LEADER : Role.MEMBER);
        u.setPassword(encoder.encode(password));
        users.save(u);
        return true;
    }

    /** Admin changes someone's role. The admin role itself cannot be handed out here. */
    @Transactional
    public boolean assignRole(Integer userId, String newRole) {
        if (!ASSIGNABLE.contains(newRole)) return false;
        return users.findById(userId).filter(u -> !Role.ADMIN.equals(u.getRole()))
                .map(u -> { u.setRole(newRole); return true; }).orElse(false);
    }

    public List<User> all() { return users.findAllByOrderByFullName(); }
    public List<User> byRole(String role) { return users.findByRoleOrderByFullName(role); }
}
