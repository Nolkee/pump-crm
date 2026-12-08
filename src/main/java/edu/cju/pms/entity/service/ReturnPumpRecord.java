package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pms_return_pump")
public class ReturnPumpRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String pumpNo;

    private Long contractId;

    @Column(length = 40)
    private String contractCode;

    @Column(length = 120)
    private String customerName;

    @Column(length = 80)
    private String pumpModel;

    private Integer quantity = 1;

    @Column(length = 300)
    private String techTerms;

    @Column(length = 60)
    private String paymentStatus;

    @Column(length = 120)
    private String installDrawing;

    @Column(length = 120)
    private String packingList;

    /** 产品零部件配置清单 */
    @Column(columnDefinition = "TEXT")
    private String partsConfig;

    private LocalDate returnDate;

    @Column(length = 200)
    private String returnReason;

    /** 维修进度信息：换件清单、拆解报告、运行部计划、装配扣套时间、预计发货时间 */
    @Column(length = 300)
    private String replacePartsList;

    @Column(length = 150)
    private String disassemblyReport;

    @Column(length = 120)
    private String operationPlan;

    private LocalDate assemblyTime;
    private LocalDate expectedShipDate;

    /** RETURNED / DISASSEMBLED / REPAIRING / ASSEMBLING / SHIPPED */
    @Column(length = 30)
    private String repairStatus = "REPAIRING";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPumpNo() { return pumpNo; }
    public void setPumpNo(String pumpNo) { this.pumpNo = pumpNo; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPumpModel() { return pumpModel; }
    public void setPumpModel(String pumpModel) { this.pumpModel = pumpModel; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getTechTerms() { return techTerms; }
    public void setTechTerms(String techTerms) { this.techTerms = techTerms; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getInstallDrawing() { return installDrawing; }
    public void setInstallDrawing(String installDrawing) { this.installDrawing = installDrawing; }
    public String getPackingList() { return packingList; }
    public void setPackingList(String packingList) { this.packingList = packingList; }
    public String getPartsConfig() { return partsConfig; }
    public void setPartsConfig(String partsConfig) { this.partsConfig = partsConfig; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public String getReturnReason() { return returnReason; }
    public void setReturnReason(String returnReason) { this.returnReason = returnReason; }
    public String getReplacePartsList() { return replacePartsList; }
    public void setReplacePartsList(String replacePartsList) { this.replacePartsList = replacePartsList; }
    public String getDisassemblyReport() { return disassemblyReport; }
    public void setDisassemblyReport(String disassemblyReport) { this.disassemblyReport = disassemblyReport; }
    public String getOperationPlan() { return operationPlan; }
    public void setOperationPlan(String operationPlan) { this.operationPlan = operationPlan; }
    public LocalDate getAssemblyTime() { return assemblyTime; }
    public void setAssemblyTime(LocalDate assemblyTime) { this.assemblyTime = assemblyTime; }
    public LocalDate getExpectedShipDate() { return expectedShipDate; }
    public void setExpectedShipDate(LocalDate expectedShipDate) { this.expectedShipDate = expectedShipDate; }
    public String getRepairStatus() { return repairStatus; }
    public void setRepairStatus(String repairStatus) { this.repairStatus = repairStatus; }
}
