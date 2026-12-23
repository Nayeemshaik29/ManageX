package com.managex.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Integer id;
    @OneToOne(optional = false) @JoinColumn(name = "team_id", unique = true)
    private Team team;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "live_url", length = 500)
    private String liveUrl;
    @Column(name = "repo_url", length = 500)
    private String repoUrl;
    @Column(name = "demo_url", length = 500)
    private String demoUrl;
    @Column(name = "submitted_by")
    private Integer submittedBy;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Integer getId() { return id; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLiveUrl() { return liveUrl; }
    public void setLiveUrl(String liveUrl) { this.liveUrl = liveUrl; }
    public String getRepoUrl() { return repoUrl; }
    public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }
    public String getDemoUrl() { return demoUrl; }
    public void setDemoUrl(String demoUrl) { this.demoUrl = demoUrl; }
    public void setSubmittedBy(Integer submittedBy) { this.submittedBy = submittedBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
