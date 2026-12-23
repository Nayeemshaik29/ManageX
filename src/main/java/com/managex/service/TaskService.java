package com.managex.service;

import com.managex.domain.*;
import com.managex.repo.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private static final Set<String> PRIORITIES = Set.of("low", "medium", "high", "critical");
    private final TaskRepository tasks;
    private final UserRepository users;
    private final TeamRepository teams;
    private final FeedbackRepository feedback;

    public TaskService(TaskRepository tasks, UserRepository users, TeamRepository teams, FeedbackRepository feedback) {
        this.tasks = tasks;
        this.users = users;
        this.teams = teams;
        this.feedback = feedback;
    }

    public List<Task> all() { return tasks.findAllByOrderByIdDesc(); }
    public List<Task> forMember(Integer userId) { return tasks.findByAssignedToIdOrderByDeadline(userId); }

    public List<Task> forLeader(Integer leaderId) {
        List<Integer> ids = teams.findByLeaderIdOrderByName(leaderId).stream().map(Team::getId).toList();
        return ids.isEmpty() ? List.of() : tasks.findByTeamIdInOrderByIdDesc(ids);
    }

    @Transactional
    public void create(String title, String description, String priority, Integer assignedTo, Integer teamId,
                       LocalDate start, LocalDate deadline, Integer creatorId) {
        Task t = new Task();
        t.setTitle(title.trim());
        t.setDescription(description);
        t.setPriority(PRIORITIES.contains(priority) ? priority : "medium");
        if (assignedTo != null) t.setAssignedTo(users.findById(assignedTo).orElse(null));
        if (teamId != null) t.setTeam(teams.findById(teamId).orElse(null));
        t.setStartDate(start);
        t.setDeadline(deadline);
        t.setCreatedBy(users.getReferenceById(creatorId));
        tasks.save(t);
    }

    @Transactional
    public void delete(Integer taskId) { tasks.deleteById(taskId); }

    /** A member can only complete a task assigned to them. */
    @Transactional
    public boolean complete(Integer taskId, Integer memberId) {
        return tasks.findById(taskId)
                .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(memberId))
                .map(t -> { t.setStatus(Task.COMPLETED); t.setCompletedAt(LocalDateTime.now()); return true; })
                .orElse(false);
    }

    /** A leader can only change tasks that belong to one of their own teams. */
    private boolean ownedByLeader(Task t, Integer leaderId) {
        return t.getTeam() != null && t.getTeam().getLeader() != null && t.getTeam().getLeader().getId().equals(leaderId);
    }

    @Transactional
    public boolean setPriority(Integer taskId, String priority, Integer leaderId) {
        if (!PRIORITIES.contains(priority)) return false;
        return tasks.findById(taskId).filter(t -> ownedByLeader(t, leaderId))
                .map(t -> { t.setPriority(priority); return true; }).orElse(false);
    }

    @Transactional
    public boolean setDates(Integer taskId, LocalDate start, LocalDate deadline, Integer leaderId) {
        return tasks.findById(taskId).filter(t -> ownedByLeader(t, leaderId))
                .map(t -> { t.setStartDate(start); t.setDeadline(deadline); return true; }).orElse(false);
    }

    /** Leaders comment on tasks of their teams; members on tasks assigned to them. */
    @Transactional
    public boolean addFeedback(Integer taskId, String text, Integer authorId, String authorRole) {
        if (text == null || text.isBlank()) return false;
        User author = users.findById(authorId).orElse(null);
        if (author == null) return false;
        return tasks.findById(taskId).filter(t -> Role.LEADER.equals(authorRole) ? ownedByLeader(t, authorId)
                        : t.getAssignedTo() != null && t.getAssignedTo().getId().equals(authorId))
                .map(t -> {
                    Feedback f = new Feedback();
                    f.setTask(t);
                    f.setGivenBy(author);
                    f.setText(text.trim());
                    feedback.save(f);
                    return true;
                }).orElse(false);
    }

    public List<Feedback> recentFeedbackFor(Integer memberId) {
        return feedback.findTop10ByTaskAssignedToIdOrderByIdDesc(memberId);
    }
}
