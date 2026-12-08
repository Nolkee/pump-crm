package edu.cju.pms.entity.office;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_weekly_report")
public class WeeklyReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false, length = 50)
    private String userName;

    @Column(length = 60)
    private String regionName;

    @Column(nullable = false, length = 40)
    private String weekLabel;

    @Column(columnDefinition = "TEXT")
    private String thisWeekSummary;

    @Column(columnDefinition = "TEXT")
    private String nextWeekPlan;

    @Column(columnDefinition = "TEXT")
    private String issues;

    @Column(length = 300)
    private String leaderComment;

    @Column(length = 50)
    private String reviewedBy;

    private LocalDateTime reviewedAt;

    /** SUBMITTED / REVIEWED */
    @Column(length = 20)
    private String status = "SUBMITTED";

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getWeekLabel() { return weekLabel; }
    public void setWeekLabel(String weekLabel) { this.weekLabel = weekLabel; }
    public String getThisWeekSummary() { return thisWeekSummary; }
    public void setThisWeekSummary(String thisWeekSummary) { this.thisWeekSummary = thisWeekSummary; }
    public String getNextWeekPlan() { return nextWeekPlan; }
    public void setNextWeekPlan(String nextWeekPlan) { this.nextWeekPlan = nextWeekPlan; }
    public String getIssues() { return issues; }
    public void setIssues(String issues) { this.issues = issues; }
    public String getLeaderComment() { return leaderComment; }
    public void setLeaderComment(String leaderComment) { this.leaderComment = leaderComment; }
    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
