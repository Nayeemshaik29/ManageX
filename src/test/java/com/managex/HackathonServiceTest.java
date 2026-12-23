package com.managex;

import static org.junit.jupiter.api.Assertions.*;

import com.managex.domain.Role;
import com.managex.service.HackathonService;
import com.managex.service.HackathonService.SubmissionView;
import com.managex.service.TeamService;
import com.managex.service.UserService;
import com.managex.repo.UserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HackathonServiceTest {
    @Autowired HackathonService hackathon;
    @Autowired TeamService teams;
    @Autowired UserService users;
    @Autowired UserRepository repo;

    private Integer user(String name, String role) {
        users.register(name, name, name + "@x.com", Role.LEADER, "secret12");
        var u = repo.findByUsername(name).orElseThrow();
        u.setRole(role);
        return repo.save(u).getId();
    }

    @Test
    void leaderboardRanksByAverageAndPutsUnscoredLast() {
        Integer l1 = user("lead1", Role.LEADER), l2 = user("lead2", Role.LEADER), l3 = user("lead3", Role.LEADER);
        Integer j1 = user("judge1", Role.JUDGE), j2 = user("judge2", Role.JUDGE);
        teams.create("Alpha", l1); teams.create("Beta", l2); teams.create("Gamma", l3);
        Integer a = teams.ledBy(l1).get(0).getId(), b = teams.ledBy(l2).get(0).getId(), c = teams.ledBy(l3).get(0).getId();
        assertTrue(hackathon.submit(a, l1, "A", "d", "https://a.example", "", ""));
        assertTrue(hackathon.submit(b, l2, "B", "d", "https://b.example", "", ""));
        assertTrue(hackathon.submit(c, l3, "C", "d", "https://c.example", "", ""));
        Integer sa = hackathon.forTeam(a).orElseThrow().id(), sb = hackathon.forTeam(b).orElseThrow().id();

        assertTrue(hackathon.review(sa, j1, 5, 5, 5, 5, "ok"));    // 20
        assertTrue(hackathon.review(sa, j2, 7, 7, 7, 7, "good"));  // 28 -> average 24
        assertTrue(hackathon.review(sb, j1, 9, 9, 9, 9, "great")); // 36

        List<SubmissionView> board = hackathon.leaderboard();
        // other tests share the database, so look only at this test's three teams
        List<SubmissionView> mine = board.stream()
                .filter(v -> List.of("Alpha", "Beta", "Gamma").contains(v.teamName())).toList();
        assertEquals(List.of("Beta", "Alpha", "Gamma"), mine.stream().map(SubmissionView::teamName).toList());
        assertEquals(24.0, mine.get(1).avg(), 0.001);
        assertEquals(0, mine.get(2).reviews());
    }

    @Test
    void aJudgeScoringAgainReplacesTheirOldScore() {
        Integer l = user("lead4", Role.LEADER), j = user("judge3", Role.JUDGE);
        teams.create("Delta", l);
        Integer t = teams.ledBy(l).get(0).getId();
        hackathon.submit(t, l, "D", "d", "https://d.example", "", "");
        Integer s = hackathon.forTeam(t).orElseThrow().id();
        hackathon.review(s, j, 2, 2, 2, 2, "first");
        hackathon.review(s, j, 10, 10, 10, 10, "second");
        var view = hackathon.forTeam(t).orElseThrow();
        assertEquals(1, view.reviews());
        assertEquals(40.0, view.avg(), 0.001);
    }

    @Test
    void scoresOutsideOneToTenAreRefused() {
        Integer l = user("lead5", Role.LEADER), j = user("judge4", Role.JUDGE);
        teams.create("Eps", l);
        Integer t = teams.ledBy(l).get(0).getId();
        hackathon.submit(t, l, "E", "d", "https://e.example", "", "");
        Integer s = hackathon.forTeam(t).orElseThrow().id();
        assertFalse(hackathon.review(s, j, 0, 5, 5, 5, ""));
        assertFalse(hackathon.review(s, j, 5, 5, 5, 11, ""));
    }

    @Test
    void onlyTheTeamsOwnLeaderCanSubmitAndOnlyWebLinksAreAccepted() {
        Integer l = user("lead6", Role.LEADER), other = user("lead7", Role.LEADER);
        teams.create("Zeta", l);
        Integer t = teams.ledBy(l).get(0).getId();
        assertFalse(hackathon.submit(t, other, "Hijack", "d", "https://evil.example", "", ""));
        assertFalse(hackathon.submit(t, l, "Bad", "d", "javascript:alert(1)", "", ""));
        assertFalse(hackathon.submit(t, l, "Bad", "d", "https://ok.example", "ftp://x", ""));
        assertTrue(hackathon.submit(t, l, "Good", "d", "https://ok.example", "https://github.com/x/y", ""));
    }

    @Test
    void cachedLeaderboardIsRefreshedAsSoonAsAScoreChanges() {
        Integer l = user("lead8", Role.LEADER), j = user("judge5", Role.JUDGE);
        teams.create("Cachey", l);
        Integer t = teams.ledBy(l).get(0).getId();
        hackathon.submit(t, l, "Cache project", "d", "https://c.example", "", "");
        Integer s = hackathon.forTeam(t).orElseThrow().id();

        var before = hackathon.leaderboard().stream().filter(v -> v.teamName().equals("Cachey")).findFirst().orElseThrow();
        assertEquals(0, before.reviews());
        assertSame(hackathon.leaderboard(), hackathon.leaderboard());   // second call comes from the cache

        hackathon.review(s, j, 8, 8, 8, 8, "");
        var after = hackathon.leaderboard().stream().filter(v -> v.teamName().equals("Cachey")).findFirst().orElseThrow();
        assertEquals(1, after.reviews());
        assertEquals(32.0, after.avg(), 0.001);
    }
}
