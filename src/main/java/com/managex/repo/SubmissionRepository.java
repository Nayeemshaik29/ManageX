package com.managex.repo;

import com.managex.domain.Submission;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Integer> {
    Optional<Submission> findByTeamId(Integer teamId);
}
