package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.sys.AiChatLog;
import edu.cju.pms.entity.sys.AiConfig;
import edu.cju.pms.service.AiAssistantService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiAssistantService aiService;

    public AiController(AiAssistantService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        AiConfig cfg = aiService.getEffectiveConfig();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("providerName", cfg.getProviderName());
        m.put("apiBaseUrl", cfg.getApiBaseUrl());
        m.put("modelName", cfg.getModelName());
        m.put("enabled", cfg.getEnabled());
        m.put("temperature", cfg.getTemperature());
        m.put("hasApiKey", cfg.getApiKey() != null && !cfg.getApiKey().isBlank());
        m.put("apiKeyMasked", (cfg.getApiKey() != null && !cfg.getApiKey().isBlank()) ? "********" : "");
        return Result.ok(m);
    }

    @PutMapping("/config")
    @LogOperation(module = "AI大模型中枢", action = "更新大模型接口配置")
    public Result<Map<String, Object>> updateConfig(@RequestBody AiConfig incoming) {
        aiService.updateConfig(incoming);
        return getConfig();
    }

    @PostMapping("/test-connection")
    public Result<Map<String, Object>> testConnection(@RequestBody(required = false) AiConfig probe) {
        return Result.ok(aiService.testConnection(probe));
    }

    @PostMapping("/clearance-match")
    @LogOperation(module = "AI智能选型降库", action = "调用AI呆滞库选型推荐")
    public Result<Map<String, Object>> matchClearance(@RequestBody Map<String, Object> req) {
        return Result.ok(aiService.matchClearancePump(req));
    }

    @PostMapping("/opportunity-diagnose")
    @LogOperation(module = "AI商机诊断", action = "调用AI商机赢率分析")
    public Result<Map<String, Object>> diagnoseOpp(@RequestBody Map<String, Object> req) {
        Long oppId = ((Number) req.get("opportunityId")).longValue();
        return Result.ok(aiService.diagnoseOpportunity(oppId));
    }

    @PostMapping("/fault-diagnose")
    @LogOperation(module = "AI售后故障诊断", action = "调用AI故障根因与4S经验匹配")
    public Result<Map<String, Object>> diagnoseFault(@RequestBody Map<String, Object> req) {
        String model = req.get("equipmentModel") == null ? "" : String.valueOf(req.get("equipmentModel"));
        String symptom = req.get("symptom") == null ? "" : String.valueOf(req.get("symptom"));
        Long ticketId = req.get("ticketId") instanceof Number n ? n.longValue() : null;
        return Result.ok(aiService.diagnoseFault(model, symptom, ticketId));
    }

    @PostMapping("/copilot")
    @LogOperation(module = "AI经营助手", action = "自然语言经营分析问答")
    public Result<Map<String, Object>> copilot(@RequestBody Map<String, String> req) {
        return Result.ok(aiService.executiveCopilot(req.get("question")));
    }

    @GetMapping("/logs")
    public Result<List<AiChatLog>> logs() {
        return Result.ok(aiService.listRecentLogs());
    }
}
