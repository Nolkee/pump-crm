package edu.cju.pms.entity.sys;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_operation_log")
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String username;

    @Column(length = 50)
    private String module;

    @Column(length = 100)
    private String action;

    @Column(length = 300)
    private String targetInfo;

    @Column(length = 50)
    private String ip;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetInfo() { return targetInfo; }
    public void setTargetInfo(String targetInfo) { this.targetInfo = targetInfo; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
