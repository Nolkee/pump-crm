package edu.cju.pms.entity.sales;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_sales_opportunity")
public class SalesOpportunity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String oppCode;

    @Column(nullable = false, length = 140)
    private String oppName;

    private Long customerId;

    /** 登记信息较模糊时可使用临时客户名称，签订合同后必须采用正式客户 */
    @Column(length = 120)
    private String customerName;

    private Boolean temporaryCustomer = false;

    @Column(length = 60)
    private String contactName;

    @Column(length = 40)
    private String contactPhone;

    @Column(precision = 14, scale = 2)
    private BigDecimal estimatedAmount = BigDecimal.ZERO;

    private LocalDate expectedDate;

    @Column(length = 60)
    private String source;

    @Column(length = 50)
    private String deptName;

    private Long originRegionId;

    @Column(length = 60)
    private String originRegionName;

    /** 跨片区传递后的共享片区名称列表，逗号分隔 */
    @Column(length = 300)
    private String sharedRegionNames;

    /** 分配跟踪的多个销售人员姓名，逗号分隔 */
    @Column(length = 300)
    private String assignedUserNames;

    /** DRAFT(草稿可改删) / SUBMITTED(已提交不可改删) / TRACKING(跟踪中) / WON(已中标待签约) / CLOSED(已关闭) */
    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(length = 200)
    private String closeReason;

    @Column(columnDefinition = "TEXT")
    private String demandDesc;

    @Column(length = 50)
    private String creatorName;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOppCode() { return oppCode; }
    public void setOppCode(String oppCode) { this.oppCode = oppCode; }
    public String getOppName() { return oppName; }
    public void setOppName(String oppName) { this.oppName = oppName; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Boolean getTemporaryCustomer() { return temporaryCustomer; }
    public void setTemporaryCustomer(Boolean temporaryCustomer) { this.temporaryCustomer = temporaryCustomer; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public BigDecimal getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(BigDecimal estimatedAmount) { this.estimatedAmount = estimatedAmount; }
    public LocalDate getExpectedDate() { return expectedDate; }
    public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public Long getOriginRegionId() { return originRegionId; }
    public void setOriginRegionId(Long originRegionId) { this.originRegionId = originRegionId; }
    public String getOriginRegionName() { return originRegionName; }
    public void setOriginRegionName(String originRegionName) { this.originRegionName = originRegionName; }
    public String getSharedRegionNames() { return sharedRegionNames; }
    public void setSharedRegionNames(String sharedRegionNames) { this.sharedRegionNames = sharedRegionNames; }
    public String getAssignedUserNames() { return assignedUserNames; }
    public void setAssignedUserNames(String assignedUserNames) { this.assignedUserNames = assignedUserNames; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
    public String getDemandDesc() { return demandDesc; }
    public void setDemandDesc(String demandDesc) { this.demandDesc = demandDesc; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
