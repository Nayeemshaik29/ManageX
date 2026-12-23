package com.managex.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations")
public class Evaluation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "evaluation_id")
    private Integer id;
    @ManyToOne(optional = false) @JoinColumn(name = "submission_id")
    private Submission submission;
    @ManyToOne(optional = false) @JoinColumn(name = "judge_id")
    private User judge;
    private int innovation;
    private int technical;
    private int design;
    private int impact;
    @Column(columnDefinition = "TEXT")
    private String comments;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Integer getId() { return id; }
    public Submission getSubmission() { return submission; }
    public void setSubmission(Submission submission) { this.submission = submission; }
    public User getJudge() { return judge; }
    public void setJudge(User judge) { this.judge = judge; }
    public int getInnovation() { return innovation; }
    public void setInnovation(int innovation) { this.innovation = innovation; }
    public int getTechnical() { return technical; }
    public void setTechnical(int technical) { this.technical = technical; }
    public int getDesign() { return design; }
    public void setDesign(int design) { this.design = design; }
    public int getImpact() { return impact; }
    public void setImpact(int impact) { this.impact = impact; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public int total() { return innovation + technical + design + impact; }
}
