package com.managex.config;

import com.managex.domain.Role;
import com.managex.domain.User;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** The logged-in user as Spring Security sees them. */
public class AppUser implements UserDetails {
    private final Integer id;
    private final String username;
    private final String password;
    private final String fullName;
    private final String role;

    public AppUser(User u) {
        this.id = u.getId();
        this.username = u.getUsername();
        this.password = u.getPassword();
        this.fullName = u.getFullName();
        this.role = u.getRole();
    }

    public Integer getId() { return id; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(Role.authority(role)));
    }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }
}
