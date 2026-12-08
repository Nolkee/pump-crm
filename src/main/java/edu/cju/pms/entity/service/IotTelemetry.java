package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_iot_telemetry")
public class IotTelemetry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long deviceConfigId;

    @Column(length = 60)
    private String equipmentNo;

    @Column(length = 50)
    private String meterId;

    @Column(length = 30)
    private String metricType;

    private Double metricValue;

    @Column(length = 20)
    private String unit;

    private Boolean isAlarm = false;

    @Column(length = 200)
    private String alarmMsg;

    private LocalDateTime recordedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDeviceConfigId() { return deviceConfigId; }
    public void setDeviceConfigId(Long deviceConfigId) { this.deviceConfigId = deviceConfigId; }
    public String getEquipmentNo() { return equipmentNo; }
    public void setEquipmentNo(String equipmentNo) { this.equipmentNo = equipmentNo; }
    public String getMeterId() { return meterId; }
    public void setMeterId(String meterId) { this.meterId = meterId; }
    public String getMetricType() { return metricType; }
    public void setMetricType(String metricType) { this.metricType = metricType; }
    public Double getMetricValue() { return metricValue; }
    public void setMetricValue(Double metricValue) { this.metricValue = metricValue; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Boolean getIsAlarm() { return isAlarm; }
    public void setIsAlarm(Boolean isAlarm) { this.isAlarm = isAlarm; }
    public String getAlarmMsg() { return alarmMsg; }
    public void setAlarmMsg(String alarmMsg) { this.alarmMsg = alarmMsg; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
