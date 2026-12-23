package com.managex;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.managex.domain.Role;
import com.managex.repo.UserRepository;
import com.managex.service.HackathonService;
import com.managex.service.TaskService;
import com.managex.service.TeamService;
import com.managex.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Renders every page with real data, so a broken template or lazy-loading error fails the build. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RenderPagesTest {
    @Autowired MockMvc mvc;
    @Autowired UserService users;
    @Autowired UserRepository repo;
    @Autowired TeamService teams;
    @Autowired TaskService tasks;
    @Autowired HackathonService hackathon;

    private MockHttpSession login(String u, String p) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").param("username", u).param("password", p).with(csrf()))
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void everyPageRendersWithData() throws Exception {
        users.register("Page Lead", "pglead", "pglead@x.com", Role.LEADER, "secret12");
        users.register("Page Mem", "pgmem", "pgmem@x.com", Role.MEMBER, "secret12");
        users.register("Page Judge", "pgjudge", "pgjudge@x.com", Role.MEMBER, "secret12");
        var judge = repo.findByUsername("pgjudge").orElseThrow();
        users.assignRole(judge.getId(), Role.JUDGE);
        Integer lead = repo.findByUsername("pglead").orElseThrow().getId();
        Integer mem = repo.findByUsername("pgmem").orElseThrow().getId();
        teams.create("Page Team", lead);
        Integer team = teams.ledBy(lead).get(0).getId();
        teams.addMember(team, mem, lead);
        tasks.create("Render me", "desc", "high", mem, team, null, null, lead);
        Integer taskId = tasks.forMember(mem).get(0).getId();
        tasks.addFeedback(taskId, "Nice start", lead, Role.LEADER);
        hackathon.submit(team, lead, "Page Project", "d", "https://p.example", "https://github.com/p/q", "https://v.example");
        hackathon.review(hackathon.forTeam(team).orElseThrow().id(), judge.getId(), 8, 8, 8, 8, "Solid");

        mvc.perform(get("/leaderboard")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Page Project")))
                .andExpect(content().string(Matchers.containsString("https://p.example")));
        mvc.perform(get("/admin").session(login("admin", "testadmin1"))).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Render me")));
        mvc.perform(get("/judge").session(login("pgjudge", "secret12"))).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Page Project")));
        mvc.perform(get("/leader").session(login("pglead", "secret12"))).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Solid")));
        mvc.perform(get("/member").session(login("pgmem", "secret12"))).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Nice start")));
    }
}
