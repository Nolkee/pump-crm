package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_iot_device_config")
public class IotDeviceConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 180)
    private String spacePath;

    @Column(length = 120)
    private String customerName;

    @Column(nullable = false, length = 60)
    private String equipmentNo;

    @Column(length = 120)
    private String equipmentName;

    @Column(nullable = false, unique = true, length = 50)
    private String meterId;

    /** FLOW / PRESSURE / TEMPERATURE / CURRENT / VIBRATION */
    @Column(length = 30)
    private String meterType;

    @Column(length = 20)
    private String meterUnit;

    @Column(length = 60)
    private String pointCode;

    @Column(length = 80)
    private String pointName;

    /** REAL / VIRTUAL */
    @Column(length = 20)
    private String pointMode = "REAL";

    @Column(length = 200)
    private String formulaExpr;

    private Double ratio = 1.0;

    private Double alarmMin;
    private Double alarmMax;

    @Column(length = 80)
    private String analysisGroup;

    private Double latestValue;

    /** NORMAL / ALARM / OFFLINE */
    @Column(length = 20)
    private String status = "NORMAL";

    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSpacePath() { return spacePath; }
    public void setSpacePath(String spacePath) { this.spacePath = spacePath; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getEquipmentNo() { return equipmentNo; }
    public void setEquipmentNo(String equipmentNo) { this.equipmentNo = equipmentNo; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public String getMeterId() { return meterId; }
    public void setMeterId(String meterId) { this.meterId = meterId; }
    public String getMeterType() { return meterType; }
    public void setMeterType(String meterType) { this.meterType = meterType; }
    public String getMeterUnit() { return meterUnit; }
    public void setMeterUnit(String meterUnit) { this.meterUnit = meterUnit; }
    public String getPointCode() { return pointCode; }
    public void setPointCode(String pointCode) { this.pointCode = pointCode; }
    public String getPointName() { return pointName; }
    public void setPointName(String pointName) { this.pointName = pointName; }
    public String getPointMode() { return pointMode; }
    public void setPointMode(String pointMode) { this.pointMode = pointMode; }
    public String getFormulaExpr() { return formulaExpr; }
    public void setFormulaExpr(String formulaExpr) { this.formulaExpr = formulaExpr; }
    public Double getRatio() { return ratio; }
    public void setRatio(Double ratio) { this.ratio = ratio; }
    public Double getAlarmMin() { return alarmMin; }
    public void setAlarmMin(Double alarmMin) { this.alarmMin = alarmMin; }
    public Double getAlarmMax() { return alarmMax; }
    public void setAlarmMax(Double alarmMax) { this.alarmMax = alarmMax; }
    public String getAnalysisGroup() { return analysisGroup; }
    public void setAnalysisGroup(String analysisGroup) { this.analysisGroup = analysisGroup; }
    public Double getLatestValue() { return latestValue; }
    public void setLatestValue(Double latestValue) { this.latestValue = latestValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
