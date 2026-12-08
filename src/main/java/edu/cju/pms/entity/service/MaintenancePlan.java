package edu.cju.pms.entity.service;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pms_maintenance_plan")
public class MaintenancePlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** MODEL_CATEGORY(按设备大类，每大类唯一一套) / SPECIFIC_EQUIPMENT(按具体设备) */
    @Column(nullable = false, length = 30)
    private String planScope;

    @Column(nullable = false, length = 80)
    private String targetKey;

    @Column(length = 120)
    private String targetName;

    private Integer cycleDays = 90;

    private LocalDate nextDueDate;

    @Column(columnDefinition = "TEXT")
    private String maintenanceContent;

    @Column(length = 300)
    private String sparePartsList;

    /** ACTIVE / DUE_SOON / OVERDUE / DONE */
    @Column(length = 20)
    private String status = "ACTIVE";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlanScope() { return planScope; }
    public void setPlanScope(String planScope) { this.planScope = planScope; }
    public String getTargetKey() { return targetKey; }
    public void setTargetKey(String targetKey) { this.targetKey = targetKey; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public Integer getCycleDays() { return cycleDays; }
    public void setCycleDays(Integer cycleDays) { this.cycleDays = cycleDays; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
    public String getMaintenanceContent() { return maintenanceContent; }
    public void setMaintenanceContent(String maintenanceContent) { this.maintenanceContent = maintenanceContent; }
    public String getSparePartsList() { return sparePartsList; }
    public void setSparePartsList(String sparePartsList) { this.sparePartsList = sparePartsList; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
