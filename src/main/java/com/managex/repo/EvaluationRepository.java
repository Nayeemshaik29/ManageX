package com.managex.repo;

import com.managex.domain.Evaluation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationRepository extends JpaRepository<Evaluation, Integer> {
    List<Evaluation> findBySubmissionIdOrderById(Integer submissionId);
    Optional<Evaluation> findBySubmissionIdAndJudgeId(Integer submissionId, Integer judgeId);
}
