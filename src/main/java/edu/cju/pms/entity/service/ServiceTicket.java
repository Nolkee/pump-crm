package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_service_ticket")
public class ServiceTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String ticketCode;

    /** FAULT_HANDLING(故障处理) / INSTALLATION(安装调试) / PAID_SERVICE(有偿售后) / FREE_WARRANTY(无偿三包) */
    @Column(nullable = false, length = 30)
    private String serviceType;

    private Long contractId;

    @Column(length = 40)
    private String contractCode;

    private Long customerId;

    @Column(length = 120)
    private String customerName;

    @Column(length = 100)
    private String paymentPlan;

    @Column(length = 60)
    private String equipmentNo;

    @Column(length = 80)
    private String equipmentModel;

    @Column(columnDefinition = "TEXT")
    private String faultDesc;

    @Column(length = 200)
    private String requestAttachment;

    @Column(length = 200)
    private String repairPlanAttachment;

    /** NOT_REQUIRED / PENDING / APPROVED_FREE / REJECTED_CHARGE */
    @Column(length = 25)
    private String warrantyApprovalStatus = "NOT_REQUIRED";

    @Column(length = 50)
    private String assigneeName;

    /** PENDING_APPROVAL / ASSIGNED / IN_PROGRESS / COMPLETED / VISIT_ASSIGNED / CLOSED */
    @Column(length = 25)
    private String status = "ASSIGNED";

    @Column(length = 50)
    private String regionLeaderName;

    @Column(length = 50)
    private String visitAssigneeName;

    private Integer evaluationScore;

    @Column(columnDefinition = "TEXT")
    private String evaluationComment;

    @Column(length = 50)
    private String creatorName;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime completedAt;
    private LocalDateTime closedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPaymentPlan() { return paymentPlan; }
    public void setPaymentPlan(String paymentPlan) { this.paymentPlan = paymentPlan; }
    public String getEquipmentNo() { return equipmentNo; }
    public void setEquipmentNo(String equipmentNo) { this.equipmentNo = equipmentNo; }
    public String getEquipmentModel() { return equipmentModel; }
    public void setEquipmentModel(String equipmentModel) { this.equipmentModel = equipmentModel; }
    public String getFaultDesc() { return faultDesc; }
    public void setFaultDesc(String faultDesc) { this.faultDesc = faultDesc; }
    public String getRequestAttachment() { return requestAttachment; }
    public void setRequestAttachment(String requestAttachment) { this.requestAttachment = requestAttachment; }
    public String getRepairPlanAttachment() { return repairPlanAttachment; }
    public void setRepairPlanAttachment(String repairPlanAttachment) { this.repairPlanAttachment = repairPlanAttachment; }
    public String getWarrantyApprovalStatus() { return warrantyApprovalStatus; }
    public void setWarrantyApprovalStatus(String warrantyApprovalStatus) { this.warrantyApprovalStatus = warrantyApprovalStatus; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRegionLeaderName() { return regionLeaderName; }
    public void setRegionLeaderName(String regionLeaderName) { this.regionLeaderName = regionLeaderName; }
    public String getVisitAssigneeName() { return visitAssigneeName; }
    public void setVisitAssigneeName(String visitAssigneeName) { this.visitAssigneeName = visitAssigneeName; }
    public Integer getEvaluationScore() { return evaluationScore; }
    public void setEvaluationScore(Integer evaluationScore) { this.evaluationScore = evaluationScore; }
    public String getEvaluationComment() { return evaluationComment; }
    public void setEvaluationComment(String evaluationComment) { this.evaluationComment = evaluationComment; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}
