package edu.cju.pms.entity.contract;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_sales_contract")
public class SalesContract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String contractCode;

    @Column(nullable = false, length = 150)
    private String contractName;

    private Long customerId;

    @Column(nullable = false, length = 120)
    private String customerName;

    private Long opportunityId;

    @Column(length = 40)
    private String deptName;

    private Long regionId;

    @Column(length = 60)
    private String regionName;

    @Column(precision = 14, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    private LocalDate signedDate;
    private LocalDate deliveryDate;

    /** 合同产品明细JSON（含已降库产品明细） */
    @Column(columnDefinition = "TEXT")
    private String itemsJson;

    /** 关联已降库产品ID列表，逗号分隔 */
    @Column(length = 200)
    private String clearanceProductIds;

    @Column(columnDefinition = "TEXT")
    private String techTerms;

    /** DRAFT / IN_APPROVAL / APPROVED / REJECTED */
    @Column(length = 20)
    private String approvalStatus = "DRAFT";

    private Integer currentStepIndex = 0;

    /** NOT_STARTED / DESIGN / PROCUREMENT / MACHINING / ASSEMBLY / SHIPPED / COMPLETED */
    @Column(length = 25)
    private String executionStatus = "NOT_STARTED";

    private Integer designProgress = 0;
    private Integer procurementProgress = 0;
    private Integer machiningProgress = 0;
    private Integer assemblyProgress = 0;

    @Column(length = 300)
    private String executionNote;

    @Column(length = 50)
    private String creatorName;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }
    public String getContractName() { return contractName; }
    public void setContractName(String contractName) { this.contractName = contractName; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Long getOpportunityId() { return opportunityId; }
    public void setOpportunityId(Long opportunityId) { this.opportunityId = opportunityId; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public LocalDate getSignedDate() { return signedDate; }
    public void setSignedDate(LocalDate signedDate) { this.signedDate = signedDate; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getItemsJson() { return itemsJson; }
    public void setItemsJson(String itemsJson) { this.itemsJson = itemsJson; }
    public String getClearanceProductIds() { return clearanceProductIds; }
    public void setClearanceProductIds(String clearanceProductIds) { this.clearanceProductIds = clearanceProductIds; }
    public String getTechTerms() { return techTerms; }
    public void setTechTerms(String techTerms) { this.techTerms = techTerms; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public Integer getCurrentStepIndex() { return currentStepIndex; }
    public void setCurrentStepIndex(Integer currentStepIndex) { this.currentStepIndex = currentStepIndex; }
    public String getExecutionStatus() { return executionStatus; }
    public void setExecutionStatus(String executionStatus) { this.executionStatus = executionStatus; }
    public Integer getDesignProgress() { return designProgress; }
    public void setDesignProgress(Integer designProgress) { this.designProgress = designProgress; }
    public Integer getProcurementProgress() { return procurementProgress; }
    public void setProcurementProgress(Integer procurementProgress) { this.procurementProgress = procurementProgress; }
    public Integer getMachiningProgress() { return machiningProgress; }
    public void setMachiningProgress(Integer machiningProgress) { this.machiningProgress = machiningProgress; }
    public Integer getAssemblyProgress() { return assemblyProgress; }
    public void setAssemblyProgress(Integer assemblyProgress) { this.assemblyProgress = assemblyProgress; }
    public String getExecutionNote() { return executionNote; }
    public void setExecutionNote(String executionNote) { this.executionNote = executionNote; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
