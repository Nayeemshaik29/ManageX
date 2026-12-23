package com.managex.repo;

import com.managex.domain.Feedback;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
    List<Feedback> findTop10ByTaskAssignedToIdOrderByIdDesc(Integer userId);
}
