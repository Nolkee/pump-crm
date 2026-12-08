package edu.cju.pms.entity.base;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_sales_region")
public class SalesRegion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String regionCode;

    @Column(nullable = false, unique = true, length = 60)
    private String regionName;

    /** 上级部门：销售处 / 成套处 / 外贸处 */
    @Column(nullable = false, length = 40)
    private String parentDept;

    @Column(length = 50)
    private String managerName;

    @Column(length = 200)
    private String description;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getParentDept() { return parentDept; }
    public void setParentDept(String parentDept) { this.parentDept = parentDept; }
    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
