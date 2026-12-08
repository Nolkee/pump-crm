package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pms_equipment_archive")
public class EquipmentArchive {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String equipmentNo;

    @Column(length = 60)
    private String equipmentCategory;

    @Column(nullable = false, length = 120)
    private String equipmentName;

    @Column(length = 80)
    private String modelCode;

    private Long contractId;

    @Column(length = 40)
    private String contractCode;

    @Column(length = 120)
    private String customerName;

    private LocalDate productionDate;
    private LocalDate warrantyUntil;

    @Column(length = 150)
    private String installLocation;

    @Column(length = 300)
    private String operatingParams;

    @Column(length = 300)
    private String partsUsed;

    @Column(columnDefinition = "TEXT")
    private String faultHistorySummary;

    /** 外供零件厂家及型号（用于质量追溯分析） */
    @Column(length = 120)
    private String externalVendor;

    @Column(length = 80)
    private String externalModel;

    @Column(length = 25)
    private String status = "RUNNING";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEquipmentNo() { return equipmentNo; }
    public void setEquipmentNo(String equipmentNo) { this.equipmentNo = equipmentNo; }
    public String getEquipmentCategory() { return equipmentCategory; }
    public void setEquipmentCategory(String equipmentCategory) { this.equipmentCategory = equipmentCategory; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public String getModelCode() { return modelCode; }
    public void setModelCode(String modelCode) { this.modelCode = modelCode; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getProductionDate() { return productionDate; }
    public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
    public LocalDate getWarrantyUntil() { return warrantyUntil; }
    public void setWarrantyUntil(LocalDate warrantyUntil) { this.warrantyUntil = warrantyUntil; }
    public String getInstallLocation() { return installLocation; }
    public void setInstallLocation(String installLocation) { this.installLocation = installLocation; }
    public String getOperatingParams() { return operatingParams; }
    public void setOperatingParams(String operatingParams) { this.operatingParams = operatingParams; }
    public String getPartsUsed() { return partsUsed; }
    public void setPartsUsed(String partsUsed) { this.partsUsed = partsUsed; }
    public String getFaultHistorySummary() { return faultHistorySummary; }
    public void setFaultHistorySummary(String faultHistorySummary) { this.faultHistorySummary = faultHistorySummary; }
    public String getExternalVendor() { return externalVendor; }
    public void setExternalVendor(String externalVendor) { this.externalVendor = externalVendor; }
    public String getExternalModel() { return externalModel; }
    public void setExternalModel(String externalModel) { this.externalModel = externalModel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
