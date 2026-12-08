package edu.cju.pms.entity.office;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_employee_whereabouts")
public class EmployeeWhereabouts {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false, length = 50)
    private String userName;

    @Column(length = 60)
    private String regionName;

    private LocalDate planDate;

    @Column(length = 120)
    private String plannedLocation;

    @Column(length = 200)
    private String plannedTask;

    @Column(length = 120)
    private String actualLocation;

    /** IN_OFFICE / BUSINESS_TRIP / CLIENT_VISIT / SITE_SERVICE / LEAVE */
    @Column(length = 30)
    private String actualStatus = "IN_OFFICE";

    @Column(length = 200)
    private String remark;

    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public LocalDate getPlanDate() { return planDate; }
    public void setPlanDate(LocalDate planDate) { this.planDate = planDate; }
    public String getPlannedLocation() { return plannedLocation; }
    public void setPlannedLocation(String plannedLocation) { this.plannedLocation = plannedLocation; }
    public String getPlannedTask() { return plannedTask; }
    public void setPlannedTask(String plannedTask) { this.plannedTask = plannedTask; }
    public String getActualLocation() { return actualLocation; }
    public void setActualLocation(String actualLocation) { this.actualLocation = actualLocation; }
    public String getActualStatus() { return actualStatus; }
    public void setActualStatus(String actualStatus) { this.actualStatus = actualStatus; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
