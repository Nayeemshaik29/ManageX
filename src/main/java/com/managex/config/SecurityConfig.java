package com.managex.config;

import com.managex.domain.Role;
import com.managex.repo.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    /** Existing accounts keep working: the stored $2a$ hashes are standard BCrypt. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return username -> users.findByUsername(username)
                .map(AppUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("unknown user"));
    }

    /** Each role lands on its own dashboard after login. */
    @Bean
    AuthenticationSuccessHandler roleRedirect() {
        return (request, response, authentication) -> {
            String role = ((AppUser) authentication.getPrincipal()).getRole();
            String target = switch (role) {
                case Role.ADMIN -> "/admin";
                case Role.LEADER -> "/leader";
                case Role.JUDGE -> "/judge";
                default -> "/member";
            };
            response.sendRedirect(request.getContextPath() + target);
        };
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, AuthenticationSuccessHandler roleRedirect) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/register", "/forgot", "/reset", "/leaderboard",
                                 "/css/**", "/error", "/actuator/health/**", "/*.jsp").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/leader/**").hasRole("TEAM_LEADER")
                .requestMatchers("/member/**").hasRole("TEAM_MEMBER")
                .requestMatchers("/judge/**").hasAnyRole("JUDGE", "ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(roleRedirect)
                .failureUrl("/login?error=invalid_credentials")
                .permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?message=logged_out").permitAll());
        return http.build();
    }
}
