package com.managex;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

import com.managex.domain.Role;
import com.managex.domain.User;
import com.managex.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;

    /** Password "oldpass123" hashed by the previous version's jBCrypt library. */
    static final String LEGACY_HASH = "$2a$10$WZADxl0Z6PFcCPLqGtRHh.KBRecAoOxVdp9CVWrhbRNbZ5pIW04u6";

    private MockHttpSession login(String username, String password, String expectRedirect) throws Exception {
        var result = mvc.perform(post("/login").param("username", username).param("password", password).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(expectRedirect)).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void publicPagesLoadAndDashboardsNeedLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/leaderboard")).andExpect(status().isOk());
        for (String p : new String[]{"/admin", "/leader", "/member", "/judge"}) {
            mvc.perform(get(p)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void oldJspAddressesRedirect() throws Exception {
        mvc.perform(get("/leaderboard.jsp")).andExpect(redirectedUrl("/leaderboard"));
        mvc.perform(get("/login.jsp")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void formsWithoutCsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/register").param("username", "x")).andExpect(status().isForbidden());
    }

    @Test
    void registeringAsAdminOrJudgeCreatesAnOrdinaryTeamMember() throws Exception {
        mvc.perform(post("/register").param("fullName", "Sneaky").param("username", "sneaky").param("email", "s@x.com")
                .param("role", "admin").param("password", "secret12").with(csrf()))
                .andExpect(redirectedUrl("/register?success=1"));
        assertEquals(Role.MEMBER, users.findByUsername("sneaky").orElseThrow().getRole());
    }

    @Test
    void eachRoleLandsOnItsOwnDashboardAndCannotOpenOthers() throws Exception {
        mvc.perform(post("/register").param("fullName", "Mem Ber").param("username", "mem1").param("email", "m1@x.com")
                .param("role", "team_member").param("password", "secret12").with(csrf()));
        mvc.perform(post("/register").param("fullName", "Lea Der").param("username", "lead1x").param("email", "l1@x.com")
                .param("role", "team_leader").param("password", "secret12").with(csrf()));
        MockHttpSession member = login("mem1", "secret12", "/member");
        MockHttpSession leader = login("lead1x", "secret12", "/leader");
        MockHttpSession admin = login("admin", "testadmin1", "/admin");

        mvc.perform(get("/member").session(member)).andExpect(status().isOk());
        mvc.perform(get("/judge").session(member)).andExpect(status().isForbidden());
        mvc.perform(get("/admin").session(member)).andExpect(status().isForbidden());
        mvc.perform(get("/leader").session(leader)).andExpect(status().isOk());
        mvc.perform(get("/admin").session(leader)).andExpect(status().isForbidden());
        mvc.perform(get("/admin").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/judge").session(admin)).andExpect(status().isOk());
        mvc.perform(post("/judge/review").param("submissionId", "1").param("innovation", "9").param("technical", "9")
                .param("design", "9").param("impact", "9").with(csrf()).session(member)).andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordIsRefused() throws Exception {
        mvc.perform(post("/login").param("username", "admin").param("password", "nope-nope").with(csrf()))
                .andExpect(redirectedUrl("/login?error=invalid_credentials"));
    }

    @Test
    void accountsCreatedByTheOldVersionStillLogIn() throws Exception {
        User u = new User();
        u.setUsername("legacy");
        u.setFullName("Legacy User");
        u.setEmail("legacy@x.com");
        u.setRole(Role.MEMBER);
        u.setPassword(LEGACY_HASH);
        users.save(u);
        login("legacy", "oldpass123", "/member");
    }

    @Test
    void pageTextIsEscapedNotRunAsHtml() throws Exception {
        mvc.perform(post("/register").param("fullName", "<script>alert(1)</script>").param("username", "xss1")
                .param("email", "xss@x.com").param("role", "team_member").param("password", "secret12").with(csrf()));
        MockHttpSession member = login("xss1", "secret12", "/member");
        mvc.perform(get("/member").session(member)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<script>alert(1)"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("&lt;script&gt;")));
    }
}
