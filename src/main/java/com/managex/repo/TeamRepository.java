package com.managex.repo;

import com.managex.domain.Team;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Integer> {
    List<Team> findByLeaderIdOrderByName(Integer leaderId);
    List<Team> findAllByOrderByName();
}
