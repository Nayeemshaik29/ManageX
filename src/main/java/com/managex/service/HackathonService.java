package com.managex.service;

import com.managex.domain.*;
import com.managex.repo.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Project submissions, judge scores and the leaderboard. */
@Service
public class HackathonService {

    /** One submission with its scores, ready for a page. avg is out of 40; mine* holds the viewing judge's scores. */
    public record SubmissionView(Integer id, Integer teamId, String teamName, String leaderName, String title,
                                 String description, String liveUrl, String repoUrl, String demoUrl, int teamSize,
                                 int reviews, double avg, Evaluation mine) {
        public boolean reviewedByMe() { return mine != null; }
        /** Links for pages: always plain http(s) or "#". */
        public String liveLink() { return safe(liveUrl); }
        public String repoLink() { return safe(repoUrl); }
        public String demoLink() { return safe(demoUrl); }
    }

    private final SubmissionRepository submissions;
    private final EvaluationRepository evaluations;
    private final TeamRepository teams;
    private final UserRepository users;

    public HackathonService(SubmissionRepository submissions, EvaluationRepository evaluations,
                            TeamRepository teams, UserRepository users) {
        this.submissions = submissions;
        this.evaluations = evaluations;
        this.teams = teams;
        this.users = users;
    }

    /** Only http(s) links are accepted, which blocks javascript: links. */
    public static boolean isWebUrl(String s) {
        if (s == null) return false;
        String l = s.trim().toLowerCase();
        return l.startsWith("https://") || l.startsWith("http://");
    }

    @CacheEvict(cacheNames = "leaderboard", allEntries = true)
    @Transactional
    public boolean submit(Integer teamId, Integer leaderId, String title, String description,
                          String liveUrl, String repoUrl, String demoUrl) {
        if (title == null || title.isBlank() || !isWebUrl(liveUrl)
                || (notBlank(repoUrl) && !isWebUrl(repoUrl)) || (notBlank(demoUrl) && !isWebUrl(demoUrl))) {
            return false;
        }
        Team team = teams.findById(teamId).filter(t -> t.getLeader() != null && t.getLeader().getId().equals(leaderId)).orElse(null);
        if (team == null) return false;
        Submission s = submissions.findByTeamId(teamId).orElseGet(Submission::new);
        s.setTeam(team);
        s.setTitle(cut(title.trim(), 150));
        s.setDescription(cut(description == null ? "" : description.trim(), 4000));
        s.setLiveUrl(cut(liveUrl.trim(), 500));
        s.setRepoUrl(notBlank(repoUrl) ? cut(repoUrl.trim(), 500) : "");
        s.setDemoUrl(notBlank(demoUrl) ? cut(demoUrl.trim(), 500) : "");
        s.setSubmittedBy(leaderId);
        submissions.save(s);
        return true;
    }

    /** One review per judge per submission; scoring again updates the old one. Each score is 1 to 10. */
    @CacheEvict(cacheNames = "leaderboard", allEntries = true)
    @Transactional
    public boolean review(Integer submissionId, Integer judgeId, int innovation, int technical, int design,
                          int impact, String comments) {
        for (int v : new int[]{innovation, technical, design, impact}) if (v < 1 || v > 10) return false;
        Submission s = submissions.findById(submissionId).orElse(null);
        if (s == null) return false;
        Evaluation e = evaluations.findBySubmissionIdAndJudgeId(submissionId, judgeId).orElseGet(Evaluation::new);
        e.setSubmission(s);
        e.setJudge(users.getReferenceById(judgeId));
        e.setInnovation(innovation);
        e.setTechnical(technical);
        e.setDesign(design);
        e.setImpact(impact);
        e.setComments(cut(comments == null ? "" : comments.trim(), 2000));
        evaluations.save(e);
        return true;
    }

    /** All submissions, newest first. judgeId is the viewing judge (or null). */
    @Transactional(readOnly = true)
    public List<SubmissionView> list(Integer judgeId) {
        // two queries in total (submissions, evaluations) instead of one per submission
        Map<Integer, List<Evaluation>> byId = evaluations.findAll().stream()
                .collect(Collectors.groupingBy(e -> e.getSubmission().getId()));
        List<SubmissionView> out = new ArrayList<>();
        for (Submission s : submissions.findAll()) {
            List<Evaluation> evs = byId.getOrDefault(s.getId(), List.of());
            double avg = evs.stream().mapToInt(Evaluation::total).average().orElse(0);
            Evaluation mine = judgeId == null ? null
                    : evs.stream().filter(e -> e.getJudge().getId().equals(judgeId)).findFirst().orElse(null);
            Team t = s.getTeam();
            out.add(new SubmissionView(s.getId(), t.getId(), t.getName(),
                    t.getLeader() == null ? "" : t.getLeader().getFullName(), s.getTitle(), s.getDescription(),
                    s.getLiveUrl(), s.getRepoUrl(), s.getDemoUrl(), t.size(), evs.size(), avg, mine));
        }
        out.sort(Comparator.comparing(SubmissionView::id).reversed());
        return out;
    }

    /** Ranked by average judge score; unreviewed projects last. Cached; cleared when a project or score changes. */
    @Cacheable("leaderboard")
    public List<SubmissionView> leaderboard() {
        List<SubmissionView> list = list(null);
        list.sort(Comparator.<SubmissionView>comparingInt(s -> s.reviews() > 0 ? 0 : 1)
                .thenComparing(Comparator.comparingDouble(SubmissionView::avg).reversed())
                .thenComparing(SubmissionView::teamName, Comparator.nullsLast(Comparator.naturalOrder())));
        return List.copyOf(list);
    }

    public Optional<SubmissionView> forTeam(Integer teamId) {
        return list(null).stream().filter(s -> s.teamId().equals(teamId)).findFirst();
    }

    @Transactional(readOnly = true)
    public List<Evaluation> reviewsFor(Integer submissionId) {
        List<Evaluation> evs = evaluations.findBySubmissionIdOrderById(submissionId);
        evs.forEach(e -> e.getJudge().getFullName());
        return evs;
    }

    public static String safe(String url) { return isWebUrl(url) ? url.trim() : "#"; }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
    private static String cut(String s, int max) { return s.length() > max ? s.substring(0, max) : s; }
}
