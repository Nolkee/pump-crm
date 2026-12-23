package edu.cju.pms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cju.pms.common.AuthContext;
import edu.cju.pms.entity.base.Customer;
import edu.cju.pms.entity.base.Product;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.entity.sales.OpportunityTrack;
import edu.cju.pms.entity.sales.SalesOpportunity;
import edu.cju.pms.entity.service.IotTelemetry;
import edu.cju.pms.entity.service.ServiceExperience;
import edu.cju.pms.entity.service.ServiceTicket;
import edu.cju.pms.entity.sys.AiChatLog;
import edu.cju.pms.entity.sys.AiConfig;
import edu.cju.pms.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiAssistantService {
    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);

    private final AiConfigRepository aiConfigRepo;
    private final AiChatLogRepository chatLogRepo;
    private final ProductRepository productRepo;
    private final SalesOpportunityRepository oppRepo;
    private final OpportunityTrackRepository trackRepo;
    private final CustomerRepository customerRepo;
    private final SalesContractRepository contractRepo;
    private final ReceivablePlanRepository planRepo;
    private final ServiceTicketRepository ticketRepo;
    private final ServiceExperienceRepository expRepo;
    private final IotTelemetryRepository telemetryRepo;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.api-base-url:https://api.deepseek.com/v1}")
    private String defaultBaseUrl;

    @Value("${app.ai.api-key:}")
    private String defaultApiKey;

    @Value("${app.ai.model:deepseek-chat}")
    private String defaultModel;

    @Value("${app.ai.timeout-seconds:25}")
    private int timeoutSeconds;

    public AiAssistantService(AiConfigRepository aiConfigRepo,
                              AiChatLogRepository chatLogRepo,
                              ProductRepository productRepo,
                              SalesOpportunityRepository oppRepo,
                              OpportunityTrackRepository trackRepo,
                              CustomerRepository customerRepo,
                              SalesContractRepository contractRepo,
                              ReceivablePlanRepository planRepo,
                              ServiceTicketRepository ticketRepo,
                              ServiceExperienceRepository expRepo,
                              IotTelemetryRepository telemetryRepo,
                              ObjectMapper objectMapper) {
        this.aiConfigRepo = aiConfigRepo;
        this.chatLogRepo = chatLogRepo;
        this.productRepo = productRepo;
        this.oppRepo = oppRepo;
        this.trackRepo = trackRepo;
        this.customerRepo = customerRepo;
        this.contractRepo = contractRepo;
        this.planRepo = planRepo;
        this.ticketRepo = ticketRepo;
        this.expRepo = expRepo;
        this.telemetryRepo = telemetryRepo;
        this.objectMapper = objectMapper;
    }

    public AiConfig getEffectiveConfig() {
        List<AiConfig> list = aiConfigRepo.findAll();
        if (!list.isEmpty()) {
            return list.get(0);
        }
        AiConfig cfg = new AiConfig();
        cfg.setApiBaseUrl(defaultBaseUrl);
        cfg.setApiKey(defaultApiKey);
        cfg.setModelName(defaultModel);
        cfg.setEnabled(true);
        cfg.setTemperature(0.3);
        return aiConfigRepo.save(cfg);
    }

    public AiConfig updateConfig(AiConfig incoming) {
        AiConfig cfg = getEffectiveConfig();
        if (incoming.getProviderName() != null) cfg.setProviderName(incoming.getProviderName());
        if (incoming.getApiBaseUrl() != null) cfg.setApiBaseUrl(incoming.getApiBaseUrl().trim());
        if (incoming.getApiKey() != null && !incoming.getApiKey().equals("********")) {
            cfg.setApiKey(incoming.getApiKey().trim());
        }
        if (incoming.getModelName() != null) cfg.setModelName(incoming.getModelName().trim());
        if (incoming.getEnabled() != null) cfg.setEnabled(incoming.getEnabled());
        if (incoming.getTemperature() != null) cfg.setTemperature(incoming.getTemperature());
        cfg.setUpdatedAt(LocalDateTime.now());
        return aiConfigRepo.save(cfg);
    }

    public List<AiChatLog> listRecentLogs() {
        return chatLogRepo.findTop30ByOrderByCreatedAtDesc();
    }

    public Map<String, Object> testConnection(AiConfig probe) {
        AiConfig eff = getEffectiveConfig();
        AiConfig cfg = new AiConfig();
        cfg.setApiBaseUrl(probe != null && probe.getApiBaseUrl() != null && !probe.getApiBaseUrl().isBlank()
                ? probe.getApiBaseUrl().trim() : eff.getApiBaseUrl());
        cfg.setModelName(probe != null && probe.getModelName() != null && !probe.getModelName().isBlank()
                ? probe.getModelName().trim() : eff.getModelName());
        String key = (probe != null && probe.getApiKey() != null && !probe.getApiKey().equals("********"))
                ? probe.getApiKey().trim() : eff.getApiKey();
        cfg.setApiKey(key);
        cfg.setTemperature(0.1);

        long t0 = System.currentTimeMillis();
        if (key == null || key.isBlank()) {
            return Map.of(
                    "connected", false,
                    "mode", "FALLBACK",
                    "latencyMs", System.currentTimeMillis() - t0,
                    "message", "未填写云端 API Key，系统将使用内置重泵领域智能引擎（完全离线可用）。"
            );
        }
        try {
            String reply = callOpenAiCompatible(cfg, "请简短回复OK", "连通性测试");
            return Map.of(
                    "connected", true,
                    "mode", "LLM",
                    "model", cfg.getModelName(),
                    "latencyMs", System.currentTimeMillis() - t0,
                    "message", "云端大模型连通成功！模型响应：" + (reply != null && reply.length() > 60 ? reply.substring(0, 60) + "..." : reply)
            );
        } catch (Exception e) {
            return Map.of(
                    "connected", false,
                    "mode", "FALLBACK",
                    "latencyMs", System.currentTimeMillis() - t0,
                    "message", "云端连接失败（" + e.getMessage() + "），调用时将自动降级至内置领域引擎。"
            );
        }
    }

    /**
     * 场景一：AI 智能选型与呆滞库降库顾问
     */
    public Map<String, Object> matchClearancePump(Map<String, Object> req) {
        long t0 = System.currentTimeMillis();
        Double reqFlow = toDouble(req.get("flowRate"));
        Double reqHead = toDouble(req.get("head"));
        Double reqPower = toDouble(req.get("motorPower"));
        Double reqCaliber = toDouble(req.get("caliber"));
        String reqMaterial = req.get("material") == null ? "" : String.valueOf(req.get("material"));
        String extraNote = req.get("requirementText") == null ? "" : String.valueOf(req.get("requirementText"));

        List<Product> stagnant = productRepo.findByIsStagnantTrueAndClearanceStatusOrderByIdDesc("AVAILABLE");
        List<Map<String, Object>> scored = new ArrayList<>();
        for (Product p : stagnant) {
            double score = computePumpMatchScore(p, reqFlow, reqHead, reqPower, reqCaliber, reqMaterial);
            BigDecimal base = p.getBasePrice() == null ? BigDecimal.ZERO : p.getBasePrice();
            BigDecimal stag = p.getStagnantPrice() == null ? base : p.getStagnantPrice();
            BigDecimal saving = base.subtract(stag);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productId", p.getId());
            item.put("name", p.getName());
            item.put("modelCode", p.getModelCode());
            item.put("category", p.getCategory());
            item.put("caliber", p.getCaliber());
            item.put("flowRate", p.getFlowRate());
            item.put("head", p.getHead());
            item.put("motorPower", p.getMotorPower());
            item.put("material", p.getMaterial());
            item.put("basePrice", base);
            item.put("stagnantPrice", stag);
            item.put("saving", saving);
            item.put("stockQty", p.getStockQty());
            item.put("matchScore", Math.round(score * 10.0) / 10.0);
            scored.add(item);
        }
        scored.sort((a, b) -> Double.compare((Double) b.get("matchScore"), (Double) a.get("matchScore")));
        List<Map<String, Object>> topMatches = scored.stream().limit(4).toList();

        String systemPrompt = "你是重庆水泵厂资深水泵选型与降库专家。请结合客户工况与呆滞库存候选清单，给出简洁、专业、可直接用于拜访客户的推荐方案、技术偏差说明、降本收益分析及销售沟通话术（使用清晰的中文Markdown分点输出）。";
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("客户工况需求：流量=").append(reqFlow).append("m3/h，扬程=").append(reqHead)
                .append("m，功率=").append(reqPower).append("kW，口径=").append(reqCaliber)
                .append("mm，材质偏好=").append(reqMaterial.isBlank() ? "不限" : reqMaterial)
                .append("，补充说明=").append(extraNote).append("\n\n当前可用呆滞库候选设备（已按算法初筛匹配度排序）：\n");
        for (Map<String, Object> m : topMatches) {
            userPrompt.append(String.format("- %s（型号 %s，匹配度 %.1f%%）：流量%s m3/h、扬程%s m、功率%s kW、口径%s mm、材质%s；原价¥%s，降库价¥%s（立省¥%s），现货%s台\n",
                    m.get("name"), m.get("modelCode"), m.get("matchScore"),
                    m.get("flowRate"), m.get("head"), m.get("motorPower"), m.get("caliber"),
                    m.get("material"), m.get("basePrice"), m.get("stagnantPrice"), m.get("saving"), m.get("stockQty")));
        }

        String fallback = buildClearanceFallback(reqFlow, reqHead, reqPower, reqCaliber, reqMaterial, extraNote, topMatches);
        return executeAndLog("CLEARANCE_MATCH", userPrompt.toString(), systemPrompt, fallback, Map.of("candidates", topMatches), t0);
    }

    /**
     * 场景二：AI 商机赢率诊断与报价/投标策略
     */
    public Map<String, Object> diagnoseOpportunity(Long opportunityId) {
        long t0 = System.currentTimeMillis();
        SalesOpportunity opp = oppRepo.findById(opportunityId).orElse(null);
        if (opp == null) {
            return Map.of("mode", "FALLBACK", "answer", "未找到指定销售机会，请先选择一条商机记录。");
        }
        List<OpportunityTrack> tracks = trackRepo.findByOpportunityIdOrderByTrackTimeDesc(opportunityId);
        Customer customer = opp.getCustomerId() != null ? customerRepo.findById(opp.getCustomerId()).orElse(null) : null;
        List<SalesContract> histContracts = opp.getCustomerId() != null
                ? contractRepo.findByCustomerIdOrderByCreatedAtDesc(opp.getCustomerId()) : List.of();

        // 计算量化赢率基准分
        int winScore = 48;
        if (customer != null) {
            if ("AAA".equals(customer.getCreditRating())) winScore += 14;
            else if ("AA".equals(customer.getCreditRating())) winScore += 8;
        }
        if (Boolean.FALSE.equals(opp.getTemporaryCustomer())) winScore += 8;
        if (!histContracts.isEmpty()) winScore += 12;
        winScore += Math.min(15, tracks.size() * 5);
        if (opp.getAssignedUserNames() != null && !opp.getAssignedUserNames().isBlank()) winScore += 5;
        if ("WON".equals(opp.getStatus())) winScore = 95;
        if ("CLOSED".equals(opp.getStatus())) winScore = 10;
        winScore = Math.max(5, Math.min(96, winScore));

        String systemPrompt = "你是重泵公司市场部资深B2B工业品销售总监。请依据商机全量档案给出：1）赢率评估与核心依据；2）主要风险点；3）报价与降库组合策略；4）未来7天可执行跟进计划。";
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append(String.format("商机编号：%s\n商机名称：%s\n客户：%s（%s）\n预计金额：¥%s\n预计成交日：%s\n状态：%s\n负责片区：%s（共享片区：%s）\n跟踪人员：%s\n需求描述：%s\n客户历史合同数：%d\n最新跟踪记录（%d条）：\n",
                opp.getOppCode(), opp.getOppName(), opp.getCustomerName(),
                Boolean.TRUE.equals(opp.getTemporaryCustomer()) ? "临时客户-签约前需转正式档案" : "正式客户/信用" + (customer != null ? customer.getCreditRating() : "未知"),
                opp.getEstimatedAmount(), opp.getExpectedDate(), opp.getStatus(),
                opp.getOriginRegionName(), opp.getSharedRegionNames(), opp.getAssignedUserNames(),
                opp.getDemandDesc(), histContracts.size(), tracks.size()));
        tracks.stream().limit(5).forEach(tr ->
                userPrompt.append("  - [").append(tr.getStage()).append("] ").append(tr.getContent())
                        .append("（下一步：").append(tr.getNextPlan()).append("）\n"));

        String fallback = buildOppFallback(opp, customer, histContracts, tracks, winScore);
        return executeAndLog("OPP_DIAGNOSIS", userPrompt.toString(), systemPrompt, fallback,
                Map.of("winScore", winScore, "trackCount", tracks.size(), "historyContractCount", histContracts.size()), t0);
    }

    /**
     * 场景三：AI 售后故障智能诊断与 4S 经验库匹配
     */
    public Map<String, Object> diagnoseFault(String equipmentModel, String symptom, Long ticketId) {
        long t0 = System.currentTimeMillis();
        String model = equipmentModel == null ? "" : equipmentModel;
        String desc = symptom == null ? "" : symptom;
        if (ticketId != null) {
            ServiceTicket t = ticketRepo.findById(ticketId).orElse(null);
            if (t != null) {
                if (model.isBlank() && t.getEquipmentModel() != null) model = t.getEquipmentModel();
                if (desc.isBlank() && t.getFaultDesc() != null) desc = t.getFaultDesc();
            }
        }
        String finalModel = model;
        String finalDesc = desc;

        List<ServiceExperience> allExp = expRepo.findAllByOrderByCreatedAtDesc();
        List<ServiceExperience> matchedExp = allExp.stream()
                .sorted((a, b) -> Integer.compare(expOverlapScore(b, finalModel, finalDesc), expOverlapScore(a, finalModel, finalDesc)))
                .limit(3).toList();
        List<Product> stagnantParts = productRepo.findByCategoryAndIsStagnantTrueAndClearanceStatusOrderByIdDesc("SPARE_PART", "AVAILABLE");
        List<IotTelemetry> recentAlarms = telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc().stream().limit(5).toList();

        String systemPrompt = "你是重庆水泵厂总工程师兼4S售后诊断专家。结合故障现象、历史4S经验库案例、远程IoT报警和呆滞备件库存，输出：1）最可能故障根因排序；2）现场排查步骤；3）建议更换零部件与呆滞库替代降本方案；4）预防性保养建议。";
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("设备型号：").append(finalModel).append("\n故障现象：").append(finalDesc).append("\n\n相似4S经验案例：\n");
        for (ServiceExperience e : matchedExp) {
            userPrompt.append(String.format("- 《%s》（型号%s）：症状=%s；根因=%s；方案=%s；备件=%s\n",
                    e.getTitle(), e.getEquipmentModel(), e.getFaultSymptom(), e.getRootCause(), e.getSolution(), e.getRecommendedParts()));
        }
        userPrompt.append("\n当前呆滞库可用备品备件：\n");
        stagnantParts.stream().limit(5).forEach(p ->
                userPrompt.append(String.format("- %s（%s）：原价¥%s，降库价¥%s，现货%d\n",
                        p.getName(), p.getModelCode(), p.getBasePrice(), p.getStagnantPrice(), p.getStockQty())));

        String fallback = buildFaultFallback(finalModel, finalDesc, matchedExp, stagnantParts, recentAlarms);
        return executeAndLog("FAULT_DIAGNOSIS", userPrompt.toString(), systemPrompt, fallback,
                Map.of("matchedExperiences", matchedExp, "stagnantSpareParts", stagnantParts), t0);
    }

    /**
     * 场景四：AI 经营决策与回款风险智能问答助手（自然语言 Copilot）
     */
    public Map<String, Object> executiveCopilot(String question) {
        long t0 = System.currentTimeMillis();
        String q = (question == null || question.isBlank()) ? "请总结当前重庆水泵厂营销、合同履约、应收账逾期与呆滞降库的整体态势，并给出三条管理建议。" : question;

        long customerCount = customerRepo.count();
        List<SalesOpportunity> opps = oppRepo.findAll();
        List<SalesContract> contracts = contractRepo.findAll();
        List<ReceivablePlan> plans = planRepo.findAll();
        List<Product> stagnant = productRepo.findByIsStagnantTrueAndClearanceStatusOrderByIdDesc("AVAILABLE");
        List<ServiceTicket> tickets = ticketRepo.findAll();
        List<IotTelemetry> alarms = telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc();

        BigDecimal contractTotal = contracts.stream().map(c -> c.getTotalAmount() == null ? BigDecimal.ZERO : c.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal receivedTotal = plans.stream().map(p -> p.getReceivedAmount() == null ? BigDecimal.ZERO : p.getReceivedAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate today = LocalDate.now();
        List<ReceivablePlan> overduePlans = plans.stream()
                .filter(p -> p.getDueDate() != null && p.getDueDate().isBefore(today) && p.getReceivedAmount().compareTo(p.getPlannedAmount()) < 0)
                .toList();
        BigDecimal overdueAmount = overduePlans.stream()
                .map(p -> p.getPlannedAmount().subtract(p.getReceivedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal stagnantValue = stagnant.stream()
                .map(p -> (p.getBasePrice() == null ? BigDecimal.ZERO : p.getBasePrice()).multiply(BigDecimal.valueOf(p.getStockQty() == null ? 1 : p.getStockQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long openTickets = tickets.stream().filter(t -> !"CLOSED".equals(t.getStatus())).count();
        long activeOpps = opps.stream().filter(o -> !"CLOSED".equals(o.getStatus())).count();

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("customerCount", customerCount);
        snapshot.put("activeOpportunityCount", activeOpps);
        snapshot.put("contractCount", contracts.size());
        snapshot.put("contractTotal", contractTotal);
        snapshot.put("receivedTotal", receivedTotal);
        snapshot.put("overdueCount", overduePlans.size());
        snapshot.put("overdueAmount", overdueAmount);
        snapshot.put("stagnantCount", stagnant.size());
        snapshot.put("stagnantValue", stagnantValue);
        snapshot.put("openTicketCount", openTickets);
        snapshot.put("iotAlarmCount", alarms.size());

        String systemPrompt = "你是重庆水泵厂营销及服务一体化管理系统的AI经营决策助手。请基于系统实时统计指标精准回答用户问题，语言简明有力、数据准确、建议可落地。";
        String userPrompt = "实时业务数据快照：\n" + snapshot + "\n\n逾期应收明细："
                + overduePlans.stream().map(p -> p.getContractCode() + "(" + p.getCustomerName() + ")欠¥" + p.getPlannedAmount().subtract(p.getReceivedAmount())).toList()
                + "\n\n用户提问：" + q;

        String fallback = buildExecutiveFallback(q, snapshot, overduePlans, stagnant, alarms);
        return executeAndLog("EXEC_COPILOT", q, systemPrompt + "\n\n" + userPrompt, fallback, Map.of("snapshot", snapshot), t0);
    }

    private Map<String, Object> executeAndLog(String scene, String promptSummary, String systemPrompt,
                                              String fallbackAnswer, Map<String, Object> extras, long t0) {
        AiConfig cfg = getEffectiveConfig();
        String mode = "FALLBACK";
        String modelUsed = "CQPump-Local-Domain-Engine-v1";
        String answer = fallbackAnswer;
        String llmNote = "当前未配置云端 API Key，已自动启用内置重泵领域智能推理引擎（可在右上角 AI 配置中随时接入 DeepSeek/通义千问/智谱）。";

        if (Boolean.TRUE.equals(cfg.getEnabled()) && cfg.getApiKey() != null && !cfg.getApiKey().isBlank()) {
            try {
                String llmResp = callOpenAiCompatible(cfg, systemPrompt, promptSummary);
                if (llmResp != null && !llmResp.isBlank()) {
                    answer = llmResp;
                    mode = "LLM";
                    modelUsed = cfg.getModelName();
                    llmNote = "已通过云端大模型 [" + cfg.getModelName() + "] 实时生成。";
                }
            } catch (Exception e) {
                log.warn("云端大模型调用失败，自动降级为内置智能引擎: {}", e.getMessage());
                llmNote = "云端大模型调用异常（" + e.getMessage() + "），已无缝降级为内置领域智能引擎保障演示连续性。";
            }
        }

        long latency = System.currentTimeMillis() - t0;
        AiChatLog chatLog = new AiChatLog();
        chatLog.setUserId(AuthContext.getCurrentUserId());
        chatLog.setUsername(AuthContext.getCurrentUsername());
        chatLog.setScene(scene);
        chatLog.setPromptSummary(promptSummary.length() > 500 ? promptSummary.substring(0, 500) + "..." : promptSummary);
        chatLog.setResponseText(answer);
        chatLog.setMode(mode);
        chatLog.setModelUsed(modelUsed);
        chatLog.setLatencyMs(latency);
        chatLogRepo.save(chatLog);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("scene", scene);
        res.put("mode", mode);
        res.put("modelUsed", modelUsed);
        res.put("note", llmNote);
        res.put("latencyMs", latency);
        res.put("answer", answer);
        res.putAll(extras);
        return res;
    }

    private String callOpenAiCompatible(AiConfig cfg, String systemPrompt, String userPrompt) throws Exception {
        String base = cfg.getApiBaseUrl().endsWith("/")
                ? cfg.getApiBaseUrl().substring(0, cfg.getApiBaseUrl().length() - 1)
                : cfg.getApiBaseUrl();
        String url = base.endsWith("/chat/completions") ? base : base + "/chat/completions";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", cfg.getModelName());
        body.put("temperature", cfg.getTemperature() == null ? 0.3 : cfg.getTemperature());
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        ));

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(Math.min(10, timeoutSeconds)))
                .build();
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + cfg.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + resp.statusCode());
        }
        JsonNode root = objectMapper.readTree(resp.body());
        return root.path("choices").path(0).path("message").path("content").asText();
    }

    private double computePumpMatchScore(Product p, Double flow, Double head, Double power, Double caliber, String material) {
        double totalWeight = 0, weightedScore = 0;
        if (flow != null && flow > 0 && p.getFlowRate() != null) {
            totalWeight += 30;
            weightedScore += 30 * Math.max(0, 1.0 - Math.abs(p.getFlowRate() - flow) / Math.max(flow, 1.0));
        }
        if (head != null && head > 0 && p.getHead() != null) {
            totalWeight += 25;
            weightedScore += 25 * Math.max(0, 1.0 - Math.abs(p.getHead() - head) / Math.max(head, 1.0));
        }
        if (power != null && power > 0 && p.getMotorPower() != null) {
            totalWeight += 20;
            weightedScore += 20 * Math.max(0, 1.0 - Math.abs(p.getMotorPower() - power) / Math.max(power, 1.0));
        }
        if (caliber != null && caliber > 0 && p.getCaliber() != null) {
            totalWeight += 15;
            weightedScore += 15 * Math.max(0, 1.0 - Math.abs(p.getCaliber() - caliber) / Math.max(caliber, 1.0));
        }
        if (material != null && !material.isBlank()) {
            totalWeight += 10;
            if (p.getMaterial() != null && p.getMaterial().toLowerCase().contains(material.toLowerCase())) {
                weightedScore += 10;
            } else {
                weightedScore += 3;
            }
        }
        if (totalWeight == 0) return 82.0;
        return Math.min(99.5, (weightedScore / totalWeight) * 100.0);
    }

    private int expOverlapScore(ServiceExperience e, String model, String desc) {
        int score = 0;
        String text = ((e.getTitle() == null ? "" : e.getTitle()) + " "
                + (e.getEquipmentModel() == null ? "" : e.getEquipmentModel()) + " "
                + (e.getFaultSymptom() == null ? "" : e.getFaultSymptom()) + " "
                + (e.getRootCause() == null ? "" : e.getRootCause())).toLowerCase();
        if (model != null && !model.isBlank() && text.contains(model.toLowerCase())) score += 50;
        String[] tokens = {"振动", "泄漏", "机封", "温度", "过热", "异响", "轴承", "流量", "压力", "汽蚀", "电流", "跳闸", "磨损", "叶轮"};
        for (String tk : tokens) {
            if (desc != null && desc.contains(tk) && text.contains(tk)) score += 20;
        }
        return score;
    }

    private String buildClearanceFallback(Double flow, Double head, Double power, Double caliber,
                                          String material, String extraNote, List<Map<String, Object>> top) {
        if (top.isEmpty()) {
            return "### AI 呆滞库选型结论\n当前可用呆滞库存为空，建议直接按常规新品目录走销售报价流程，或联系计划科查询近期余料。";
        }
        Map<String, Object> best = top.get(0);
        StringBuilder sb = new StringBuilder();
        sb.append("### 一、最优呆滞降库替代方案推荐\n");
        sb.append(String.format("综合流量（%s m³/h）、扬程（%s m）、功率（%s kW）、口径（%s mm）及材质（%s）匹配计算，优先推荐 **%s（%s）**，综合工况匹配度 **%s%%**。\n\n",
                nvl(flow), nvl(head), nvl(power), nvl(caliber), material.isBlank() ? "不限" : material,
                best.get("name"), best.get("modelCode"), best.get("matchScore")));
        sb.append("### 二、候选对比与降本收益\n");
        for (int i = 0; i < top.size(); i++) {
            Map<String, Object> m = top.get(i);
            sb.append(String.format("%d. **%s（%s）** — 匹配度 **%s%%** | 参数：DN%s / %sm³/h / %sm / %skW / %s | 原价 ¥%s → 降库特价 **¥%s**（单台直省 **¥%s**，现货 %s 台）\n",
                    i + 1, m.get("name"), m.get("modelCode"), m.get("matchScore"),
                    m.get("caliber"), m.get("flowRate"), m.get("head"), m.get("motorPower"),
                    m.get("material"), m.get("basePrice"), m.get("stagnantPrice"), m.get("saving"), m.get("stockQty")));
        }
        sb.append("\n### 三、拜访客户推荐话术\n");
        sb.append(String.format("> “贵司该项目工况与我司现有一台原厂出厂检验合格的 **%s** 高度吻合。若选用该现货降库机型，不仅交货期可从常规 45 天缩短至 **7 天内发货**，单台采购成本还可直接优惠 **¥%s**，且享受重泵原厂同等三包质保。”\n",
                best.get("modelCode"), best.get("saving")));
        if (!extraNote.isBlank()) {
            sb.append("\n*已结合补充工况说明「").append(extraNote).append("」，建议签约前由技术支持核验法兰连接标准与轴封形式。*");
        }
        return sb.toString();
    }

    private String buildOppFallback(SalesOpportunity opp, Customer cust, List<SalesContract> contracts,
                                    List<OpportunityTrack> tracks, int winScore) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("### 一、商机赢率量化诊断：**%d%%**（%s）\n",
                winScore, winScore >= 75 ? "高赢率重点冲刺项目" : (winScore >= 55 ? "中等赢率需强化推进" : "早期培育/存在风险")));
        sb.append("- **客户基础**：").append(opp.getCustomerName())
                .append(Boolean.TRUE.equals(opp.getTemporaryCustomer()) ? "（当前为临时客户，签约前务必在 4.1 补录正式客户档案并核验资信）" : "（正式建档客户，信用等级 " + (cust != null ? cust.getCreditRating() : "AA") + "）").append("\n");
        sb.append("- **历史合作与活跃度**：历史已签合同 **").append(contracts.size()).append("** 份，累计有效跟踪 **").append(tracks.size()).append("** 次，预计金额 **¥").append(opp.getEstimatedAmount()).append("**。\n\n");
        sb.append("### 二、关键风险点预警\n");
        if (Boolean.TRUE.equals(opp.getTemporaryCustomer())) sb.append("1. 客户尚未正式建档，存在资信及开票信息缺失风险。\n");
        if (tracks.size() < 2) sb.append("2. 商机跟踪频次偏低，决策链关键人诉求尚未完全锁死。\n");
        if (opp.getSharedRegionNames() != null && !opp.getSharedRegionNames().isBlank()) {
            sb.append("3. 属于跨片区协同项目（共享片区：").append(opp.getSharedRegionNames()).append("），需明确主责片区报价口径避免内部撞单。\n");
        }
        sb.append("\n### 三、报价、降库与下一步跟进策略\n");
        sb.append("1. **报价组合**：参考 4.4 价格本对应部门底价，优先通过 4.2.5 检索可替代呆滞现货以提升价格竞争力与交付速度。\n");
        sb.append("2. **7天行动计划**：3日内约见客户决策层确认技术参数冻结清单；5日内提交正式报价单并启动 4.2.6 投标审批流。\n");
        return sb.toString();
    }

    private String buildFaultFallback(String model, String desc, List<ServiceExperience> exps,
                                      List<Product> stagnantParts, List<IotTelemetry> alarms) {
        StringBuilder sb = new StringBuilder();
        sb.append("### 一、故障智能诊断结论\n");
        sb.append(String.format("针对设备型号 **%s** 反馈的「%s」，结合重泵 4S 经验库与运行监测机理分析如下：\n\n",
                model.isBlank() ? "通用工业水泵" : model, desc.isBlank() ? "运行异常" : desc));
        sb.append("### 二、高匹配 4S 历史经验案例\n");
        for (int i = 0; i < exps.size(); i++) {
            ServiceExperience e = exps.get(i);
            sb.append(String.format("%d. **《%s》**（适用：%s）\n   - 典型根因：%s\n   - 处置方案：%s\n   - 建议备件：%s\n",
                    i + 1, e.getTitle(), e.getEquipmentModel(), e.getRootCause(), e.getSolution(), e.getRecommendedParts()));
        }
        sb.append("\n### 三、质保外呆滞库替代备件建议（降库增效）\n");
        if (stagnantParts.isEmpty()) {
            sb.append("- 当前无匹配呆滞备件，建议走常规备件采购通道。\n");
        } else {
            stagnantParts.stream().limit(3).forEach(p ->
                    sb.append(String.format("- **%s（%s）**：呆滞特价 ¥%s（原价 ¥%s），现货 %d 件，质保期外优先推荐可大幅压缩停机等待时间。\n",
                            p.getName(), p.getModelCode(), p.getStagnantPrice(), p.getBasePrice(), p.getStockQty())));
        }
        if (!alarms.isEmpty()) {
            sb.append("\n### 四、近期远程 IoT 异常报警关联\n");
            alarms.stream().limit(2).forEach(a ->
                    sb.append("- 设备 `").append(a.getEquipmentNo()).append("`：").append(a.getAlarmMsg()).append("\n"));
        }
        return sb.toString();
    }

    private String buildExecutiveFallback(String q, Map<String, Object> snap,
                                          List<ReceivablePlan> overduePlans, List<Product> stagnant, List<IotTelemetry> alarms) {
        StringBuilder sb = new StringBuilder();
        sb.append("### 重泵营销及服务一体化 AI 经营分析简报\n");
        sb.append("> 针对您的问题：「").append(q).append("」，已实时穿透数据库提取全厂核心指标：\n\n");
        sb.append(String.format("- **营销与合同**：正式客户 **%s** 家，在跟活跃商机 **%s** 个，累计签订合同 **%s** 份，合同总额 **¥%s**。\n",
                snap.get("customerCount"), snap.get("activeOpportunityCount"), snap.get("contractCount"), snap.get("contractTotal")));
        sb.append(String.format("- **应收回款风险**：累计实收 **¥%s**；当前逾期未回款节点 **%s** 笔，逾期金额 **¥%s**。\n",
                snap.get("receivedTotal"), snap.get("overdueCount"), snap.get("overdueAmount")));
        sb.append(String.format("- **呆滞降库潜力**：当前可盘活呆滞产品/备件 **%s** 种，账面原值 **¥%s**。\n",
                snap.get("stagnantCount"), snap.get("stagnantValue")));
        sb.append(String.format("- **售后与远程IoT**：进行中售后工单 **%s** 单，近期设备越限报警 **%s** 条。\n\n",
                snap.get("openTicketCount"), snap.get("iotAlarmCount")));

        sb.append("### 管理层重点行动建议\n");
        if (!overduePlans.isEmpty()) {
            ReceivablePlan topOverdue = overduePlans.get(0);
            sb.append(String.format("1. **专项催收**：优先跟进逾期合同 `%s`（%s，尚欠 ¥%s），由片区负责人联合销售内勤发函催收并在 4.5.2 录入到账自动冲抵。\n",
                    topOverdue.getContractCode(), topOverdue.getCustomerName(),
                    topOverdue.getPlannedAmount().subtract(topOverdue.getReceivedAmount())));
        } else {
            sb.append("1. **回款健康**：当前无逾期应收节点，继续按 4.5.1 计划提前 15 天提醒销售内勤跟进。\n");
        }
        sb.append("2. **强化降库**：在 4.2 商机报价与 4.6 质保外维修环节强制推送呆滞库高匹配设备，目标本季度消化 30% 以上呆滞库存。\n");
        if (!alarms.isEmpty()) {
            sb.append("3. **主动 4S 维保**：针对远程 IoT 已报警设备 `").append(alarms.get(0).getEquipmentNo()).append("`，主动创建售后预警工单变被动抢修为主动服务。\n");
        } else {
            sb.append("3. **4S 预防维护**：按 4.6.7 售后计划定期推送保养提醒，提升客户满意度与备件复购率。\n");
        }
        return sb.toString();
    }

    private Double toDouble(Object v) {
        if (v == null) return null;
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) return null;
        try { return Double.parseDouble(s); } catch (Exception e) { return null; }
    }

    private String nvl(Object o) {
        return o == null ? "未指定" : String.valueOf(o);
    }
}
