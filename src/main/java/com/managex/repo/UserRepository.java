package com.managex.repo;

import com.managex.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    List<User> findByRoleOrderByFullName(String role);
    List<User> findAllByOrderByFullName();
    boolean existsByRole(String role);
    boolean existsByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
}
