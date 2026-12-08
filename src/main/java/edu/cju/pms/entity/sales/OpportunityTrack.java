package edu.cju.pms.entity.sales;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_opportunity_track")
public class OpportunityTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long opportunityId;

    @Column(length = 50)
    private String trackerName;

    @Column(length = 40)
    private String stage;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 255)
    private String nextPlan;

    private LocalDateTime trackTime = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOpportunityId() { return opportunityId; }
    public void setOpportunityId(Long opportunityId) { this.opportunityId = opportunityId; }
    public String getTrackerName() { return trackerName; }
    public void setTrackerName(String trackerName) { this.trackerName = trackerName; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getNextPlan() { return nextPlan; }
    public void setNextPlan(String nextPlan) { this.nextPlan = nextPlan; }
    public LocalDateTime getTrackTime() { return trackTime; }
    public void setTrackTime(LocalDateTime trackTime) { this.trackTime = trackTime; }
}
