package com.managex.service;

import com.managex.domain.*;
import com.managex.repo.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamService {
    private final TeamRepository teams;
    private final UserRepository users;

    public TeamService(TeamRepository teams, UserRepository users) {
        this.teams = teams;
        this.users = users;
    }

    public List<Team> all() { return teams.findAllByOrderByName(); }
    public List<Team> ledBy(Integer leaderId) { return teams.findByLeaderIdOrderByName(leaderId); }

    @Transactional
    public void create(String name, Integer leaderId) {
        Team t = new Team();
        t.setName(name.trim());
        t.setLeader(users.getReferenceById(leaderId));
        teams.save(t);
    }

    /** Only the team's own leader can add members, and only team members can be added. */
    @Transactional
    public boolean addMember(Integer teamId, Integer memberId, Integer leaderId) {
        Team team = teams.findById(teamId).filter(t -> t.getLeader() != null && t.getLeader().getId().equals(leaderId)).orElse(null);
        User member = users.findById(memberId).filter(u -> Role.MEMBER.equals(u.getRole())).orElse(null);
        if (team == null || member == null) return false;
        return team.getMembers().add(member);
    }
}
