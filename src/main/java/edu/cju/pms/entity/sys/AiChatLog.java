package edu.cju.pms.entity.sys;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_ai_chat_log")
public class AiChatLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(length = 50)
    private String username;

    /** CLEARANCE_MATCH / OPP_DIAGNOSIS / FAULT_DIAGNOSIS / EXEC_COPILOT */
    @Column(length = 40)
    private String scene;

    @Column(columnDefinition = "TEXT")
    private String promptSummary;

    @Column(columnDefinition = "TEXT")
    private String responseText;

    /** LLM / FALLBACK */
    @Column(length = 20)
    private String mode;

    @Column(length = 80)
    private String modelUsed;

    private Long latencyMs;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getScene() { return scene; }
    public void setScene(String scene) { this.scene = scene; }
    public String getPromptSummary() { return promptSummary; }
    public void setPromptSummary(String promptSummary) { this.promptSummary = promptSummary; }
    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }
    public Long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(Long latencyMs) { this.latencyMs = latencyMs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
