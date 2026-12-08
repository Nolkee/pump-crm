package edu.cju.pms.entity.base;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_region_transfer_log")
public class RegionTransferLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(length = 50)
    private String userName;

    private Long fromRegionId;

    @Column(length = 60)
    private String fromRegionName;

    private Long toRegionId;

    @Column(length = 60)
    private String toRegionName;

    @Column(length = 50)
    private String operatorName;

    @Column(length = 200)
    private String reason;

    private LocalDateTime transferTime = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public Long getFromRegionId() { return fromRegionId; }
    public void setFromRegionId(Long fromRegionId) { this.fromRegionId = fromRegionId; }
    public String getFromRegionName() { return fromRegionName; }
    public void setFromRegionName(String fromRegionName) { this.fromRegionName = fromRegionName; }
    public Long getToRegionId() { return toRegionId; }
    public void setToRegionId(Long toRegionId) { this.toRegionId = toRegionId; }
    public String getToRegionName() { return toRegionName; }
    public void setToRegionName(String toRegionName) { this.toRegionName = toRegionName; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getTransferTime() { return transferTime; }
    public void setTransferTime(LocalDateTime transferTime) { this.transferTime = transferTime; }
}
