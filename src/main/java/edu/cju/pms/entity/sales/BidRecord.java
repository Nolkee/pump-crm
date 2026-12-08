package edu.cju.pms.entity.sales;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_bid_record")
public class BidRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String bidCode;

    @Column(nullable = false, length = 120)
    private String targetCompany;

    private Long opportunityId;

    @Column(length = 140)
    private String opportunityName;

    private LocalDate bidDate;

    @Column(precision = 14, scale = 2)
    private BigDecimal bidPrice = BigDecimal.ZERO;

    @Column(length = 200)
    private String bidDocName;

    /** PENDING_APPROVAL / APPROVED / REJECTED */
    @Column(length = 25)
    private String approvalStatus = "PENDING_APPROVAL";

    @Column(length = 50)
    private String approverName;

    @Column(length = 200)
    private String approvalComment;

    /** PENDING / WON(已中标) / LOST(未中标) / INVALID(废标) / ABORTED(流标) */
    @Column(length = 20)
    private String bidResult = "PENDING";

    @Column(columnDefinition = "TEXT")
    private String resultSummary;

    private Boolean archived = false;

    @Column(length = 50)
    private String creatorName;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBidCode() { return bidCode; }
    public void setBidCode(String bidCode) { this.bidCode = bidCode; }
    public String getTargetCompany() { return targetCompany; }
    public void setTargetCompany(String targetCompany) { this.targetCompany = targetCompany; }
    public Long getOpportunityId() { return opportunityId; }
    public void setOpportunityId(Long opportunityId) { this.opportunityId = opportunityId; }
    public String getOpportunityName() { return opportunityName; }
    public void setOpportunityName(String opportunityName) { this.opportunityName = opportunityName; }
    public LocalDate getBidDate() { return bidDate; }
    public void setBidDate(LocalDate bidDate) { this.bidDate = bidDate; }
    public BigDecimal getBidPrice() { return bidPrice; }
    public void setBidPrice(BigDecimal bidPrice) { this.bidPrice = bidPrice; }
    public String getBidDocName() { return bidDocName; }
    public void setBidDocName(String bidDocName) { this.bidDocName = bidDocName; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getApproverName() { return approverName; }
    public void setApproverName(String approverName) { this.approverName = approverName; }
    public String getApprovalComment() { return approvalComment; }
    public void setApprovalComment(String approvalComment) { this.approvalComment = approvalComment; }
    public String getBidResult() { return bidResult; }
    public void setBidResult(String bidResult) { this.bidResult = bidResult; }
    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
    public Boolean getArchived() { return archived; }
    public void setArchived(Boolean archived) { this.archived = archived; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
