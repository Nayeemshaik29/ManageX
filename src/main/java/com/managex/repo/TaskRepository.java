package com.managex.repo;

import com.managex.domain.Task;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findAllByOrderByIdDesc();
    List<Task> findByAssignedToIdOrderByDeadline(Integer userId);
    List<Task> findByTeamIdInOrderByIdDesc(Collection<Integer> teamIds);
}
