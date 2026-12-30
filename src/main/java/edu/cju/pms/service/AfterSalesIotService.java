package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.service.*;
import edu.cju.pms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.cju.pms.entity.sys.SysUser;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class AfterSalesIotService {
    private static final Set<String> VALID_SERVICE_TYPES = Set.of(
            "FAULT_HANDLING", "INSTALLATION", "PAID_SERVICE", "FREE_WARRANTY"
    );
    private static final Set<String> WARRANTY_APPROVER_ROLES = Set.of("ADMIN", "REGION_MANAGER");
    private static final DateTimeFormatter TICKET_CODE_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final AtomicInteger TICKET_SEQ = new AtomicInteger(0);

    private final ServiceTicketRepository ticketRepo;
    private final ServiceTrackLogRepository trackRepo;
    private final ReturnPumpRecordRepository returnPumpRepo;
    private final EquipmentArchiveRepository equipmentRepo;
    private final MaintenancePlanRepository maintenanceRepo;
    private final ServiceExperienceRepository experienceRepo;
    private final IotDeviceConfigRepository iotConfigRepo;
    private final IotTelemetryRepository telemetryRepo;
    private final SalesContractRepository contractRepo;

    public AfterSalesIotService(ServiceTicketRepository ticketRepo,
                                ServiceTrackLogRepository trackRepo,
                                ReturnPumpRecordRepository returnPumpRepo,
                                EquipmentArchiveRepository equipmentRepo,
                                MaintenancePlanRepository maintenanceRepo,
                                ServiceExperienceRepository experienceRepo,
                                IotDeviceConfigRepository iotConfigRepo,
                                IotTelemetryRepository telemetryRepo,
                                SalesContractRepository contractRepo) {
        this.ticketRepo = ticketRepo;
        this.trackRepo = trackRepo;
        this.returnPumpRepo = returnPumpRepo;
        this.equipmentRepo = equipmentRepo;
        this.maintenanceRepo = maintenanceRepo;
        this.experienceRepo = experienceRepo;
        this.iotConfigRepo = iotConfigRepo;
        this.telemetryRepo = telemetryRepo;
        this.contractRepo = contractRepo;
    }

    private String generateTicketCode() {
        String ts = LocalDateTime.now().format(TICKET_CODE_FMT);
        int seq = Math.floorMod(TICKET_SEQ.incrementAndGet(), 10000);
        int rand = ThreadLocalRandom.current().nextInt(100, 1000);
        return String.format("AS-%s-%04d-%03d", ts, seq, rand);
    }

    private void requireTicketStatus(ServiceTicket t, Set<String> allowed, String action) {
        if (!allowed.contains(t.getStatus())) {
            throw new BizException(400, "工单当前状态[" + t.getStatus() + "]不允许执行" + action + "操作");
        }
    }

    // ---- 4.6.1 售后信息录入及分配 & 4.6.4 售后服务执行管理 ----
    public List<ServiceTicket> listTickets(String status, String serviceType) {
        return ticketRepo.findAllByOrderByCreatedAtDesc().stream().filter(t -> {
            if (status != null && !status.isBlank() && !status.equals(t.getStatus())) return false;
            if (serviceType != null && !serviceType.isBlank() && !serviceType.equals(t.getServiceType())) return false;
            return true;
        }).toList();
    }

    @Transactional
    public ServiceTicket createTicket(ServiceTicket ticket) {
        if (ticket == null || ticket.getServiceType() == null || ticket.getServiceType().isBlank()) {
            throw new BizException(400, "售后服务类型不能为空");
        }
        String svcType = ticket.getServiceType().trim().toUpperCase();
        if (!VALID_SERVICE_TYPES.contains(svcType)) {
            throw new BizException(400, "不支持的售后服务类型: " + ticket.getServiceType());
        }
        ticket.setId(null);
        ticket.setServiceType(svcType);
        ticket.setCompletedAt(null);
        ticket.setClosedAt(null);
        ticket.setEvaluationScore(null);
        ticket.setEvaluationComment(null);
        ticket.setCreatedAt(LocalDateTime.now());

        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode(generateTicketCode());
        } else {
            ticket.setTicketCode(ticket.getTicketCode().trim());
        }
        if (ticket.getContractId() != null) {
            SalesContract c = contractRepo.findById(ticket.getContractId())
                    .orElseThrow(() -> new BizException(400, "关联合同不存在"));
            ticket.setContractCode(c.getContractCode());
            ticket.setCustomerId(c.getCustomerId());
            ticket.setCustomerName(c.getCustomerName());
        }
        if (ticket.getCreatorName() == null || ticket.getCreatorName().isBlank()) {
            ticket.setCreatorName(AuthContext.getCurrentRealName());
        }
        // 需求 4.6.1：选择“无偿三包”时需通过流程审核确定是否收费
        if ("FREE_WARRANTY".equals(svcType)) {
            ticket.setWarrantyApprovalStatus("PENDING");
            ticket.setStatus("PENDING_APPROVAL");
            ticket.setAssigneeName(null);
        } else {
            ticket.setWarrantyApprovalStatus("NOT_REQUIRED");
            boolean hasAssignee = ticket.getAssigneeName() != null && !ticket.getAssigneeName().isBlank();
            if (hasAssignee) ticket.setAssigneeName(ticket.getAssigneeName().trim());
            ticket.setStatus(hasAssignee ? "ASSIGNED" : "PENDING_APPROVAL");
        }
        return ticketRepo.save(ticket);
    }

    @Transactional
    public ServiceTicket approveWarranty(Long id, boolean freeApproved, String assigneeName) {
        SysUser currentUser = AuthContext.get();
        if (currentUser == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        String role = currentUser.getRole() == null ? "" : currentUser.getRole().trim().toUpperCase();
        if (!WARRANTY_APPROVER_ROLES.contains(role)) {
            throw new BizException(403, "当前角色无权审批无偿三包申请（需要角色：ADMIN 或 REGION_MANAGER）");
        }
        ServiceTicket t = ticketRepo.findById(id).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        if (!"FREE_WARRANTY".equals(t.getServiceType())) {
            throw new BizException(400, "仅无偿三包工单支持三包费用审核");
        }
        requireTicketStatus(t, Set.of("PENDING_APPROVAL"), "三包审批");
        if (!"PENDING".equals(t.getWarrantyApprovalStatus())) {
            throw new BizException(400, "当前工单已完成三包审批，请勿重复操作");
        }
        t.setWarrantyApprovalStatus(freeApproved ? "APPROVED_FREE" : "REJECTED_CHARGE");
        if (!freeApproved) {
            t.setServiceType("PAID_SERVICE");
        }
        if (assigneeName != null && !assigneeName.isBlank()) {
            t.setAssigneeName(assigneeName.trim());
        }
        t.setStatus("ASSIGNED");
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket assignTicket(Long id, String assigneeName) {
        if (assigneeName == null || assigneeName.isBlank()) {
            throw new BizException(400, "指派受理人不能为空");
        }
        ServiceTicket t = ticketRepo.findById(id).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        requireTicketStatus(t, Set.of("PENDING_APPROVAL", "ASSIGNED"), "指派处理人");
        if ("PENDING".equals(t.getWarrantyApprovalStatus())) {
            throw new BizException(400, "无偿三包工单尚未通过费用审核，禁止直接派单");
        }
        t.setAssigneeName(assigneeName.trim());
        t.setStatus("ASSIGNED");
        return ticketRepo.save(t);
    }

    public List<ServiceTrackLog> listTicketTracks(Long ticketId) {
        return trackRepo.findByTicketIdOrderByLogTimeDesc(ticketId);
    }

    @Transactional
    public ServiceTrackLog addServiceTrack(Long ticketId, ServiceTrackLog log) {
        if (log == null || log.getProgressNote() == null || log.getProgressNote().isBlank()) {
            throw new BizException(400, "售后执行进展说明不能为空");
        }
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        requireTicketStatus(t, Set.of("ASSIGNED", "IN_PROGRESS"), "补录执行记录");
        log.setId(null);
        log.setTicketId(ticketId);
        log.setProgressNote(log.getProgressNote().trim());
        if (log.getOperatorName() == null || log.getOperatorName().isBlank()) {
            log.setOperatorName(AuthContext.getCurrentRealName());
        }
        log.setLogTime(LocalDateTime.now());
        if ("ASSIGNED".equals(t.getStatus())) {
            t.setStatus("IN_PROGRESS");
            ticketRepo.save(t);
        }
        return trackRepo.save(log);
    }

    @Transactional
    public ServiceTicket completeTicket(Long ticketId, String equipmentNo, String regionLeaderName) {
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        requireTicketStatus(t, Set.of("ASSIGNED", "IN_PROGRESS"), "完工上报");
        if ("PENDING".equals(t.getWarrantyApprovalStatus())) {
            throw new BizException(400, "无偿三包工单尚未完成费用审核，不能完工");
        }
        if (equipmentNo != null && !equipmentNo.isBlank()) {
            String eqNo = equipmentNo.trim();
            t.setEquipmentNo(eqNo);
            equipmentRepo.findByEquipmentNo(eqNo).ifPresent(eq -> t.setEquipmentModel(eq.getModelCode()));
        }
        t.setRegionLeaderName(regionLeaderName == null || regionLeaderName.isBlank() ? "张明远" : regionLeaderName.trim());
        t.setStatus("COMPLETED");
        t.setCompletedAt(LocalDateTime.now());
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket assignVisit(Long ticketId, String visitAssigneeName) {
        if (visitAssigneeName == null || visitAssigneeName.isBlank()) {
            throw new BizException(400, "回访人员姓名不能为空");
        }
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        requireTicketStatus(t, Set.of("COMPLETED"), "分配回访");
        t.setVisitAssigneeName(visitAssigneeName.trim());
        t.setStatus("VISIT_ASSIGNED");
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket evaluateAndClose(Long ticketId, Integer score, String comment) {
        if (score == null || score < 1 || score > 5) {
            throw new BizException(400, "满意度评分必须为 1 到 5 之间的整数");
        }
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException(400, "售后工单不存在"));
        requireTicketStatus(t, Set.of("COMPLETED", "VISIT_ASSIGNED"), "评价关闭");
        t.setEvaluationScore(score);
        t.setEvaluationComment(comment == null ? "" : comment.trim());
        // 需求 4.6.4.2：保存评价后自动提交并关闭售后服务单
        t.setStatus("CLOSED");
        t.setClosedAt(LocalDateTime.now());
        return ticketRepo.save(t);
    }

    // ---- 4.6.2 返厂泵 / 4.6.3 维修进度 / 4.6.5 维修泵查询 ----
    public List<ReturnPumpRecord> listReturnPumps(String contractCode) {
        if (contractCode == null || contractCode.isBlank()) {
            return returnPumpRepo.findAllByOrderByIdDesc();
        }
        return returnPumpRepo.findByContractCodeContainingIgnoreCase(contractCode);
    }

    public ReturnPumpRecord saveReturnPump(ReturnPumpRecord rec) {
        if (rec == null || rec.getPumpNo() == null || rec.getPumpNo().isBlank()) {
            throw new BizException(400, "返厂泵编号不能为空");
        }
        if (rec.getQuantity() != null && rec.getQuantity() <= 0) {
            throw new BizException(400, "返厂数量必须大于0");
        }
        return returnPumpRepo.save(rec);
    }

    // ---- 4.6.7 售后4S店管理（设备台账 / 售后计划 / 售后经验） ----
    public List<EquipmentArchive> listEquipments(Long contractId, String keyword) {
        List<EquipmentArchive> list = (contractId != null)
                ? equipmentRepo.findByContractId(contractId)
                : equipmentRepo.findAllByOrderByIdDesc();
        if (keyword == null || keyword.isBlank()) return list;
        String kw = keyword.toLowerCase();
        return list.stream().filter(e ->
                (e.getEquipmentNo() != null && e.getEquipmentNo().toLowerCase().contains(kw)) ||
                (e.getEquipmentName() != null && e.getEquipmentName().toLowerCase().contains(kw)) ||
                (e.getCustomerName() != null && e.getCustomerName().toLowerCase().contains(kw)) ||
                (e.getModelCode() != null && e.getModelCode().toLowerCase().contains(kw))
        ).toList();
    }

    public EquipmentArchive saveEquipment(EquipmentArchive eq) {
        if (eq == null || eq.getEquipmentNo() == null || eq.getEquipmentNo().isBlank()) {
            throw new BizException(400, "设备编号不能为空");
        }
        eq.setEquipmentNo(eq.getEquipmentNo().trim());
        Optional<EquipmentArchive> existing = equipmentRepo.findByEquipmentNo(eq.getEquipmentNo());
        if (existing.isPresent() && (eq.getId() == null || !existing.get().getId().equals(eq.getId()))) {
            throw new BizException(400, "设备编号已存在: " + eq.getEquipmentNo());
        }
        return equipmentRepo.save(eq);
    }

    public List<MaintenancePlan> listMaintenancePlans(String planScope) {
        List<MaintenancePlan> list = (planScope != null && !planScope.isBlank())
                ? maintenanceRepo.findByPlanScopeOrderByNextDueDateAsc(planScope)
                : maintenanceRepo.findAllByOrderByNextDueDateAsc();
        LocalDate today = LocalDate.now();
        LocalDate soon = today.plusDays(15);
        for (MaintenancePlan m : list) {
            if (m.getNextDueDate() != null && !"DONE".equals(m.getStatus())) {
                if (m.getNextDueDate().isBefore(today)) m.setStatus("OVERDUE");
                else if (!m.getNextDueDate().isAfter(soon)) m.setStatus("DUE_SOON");
                else m.setStatus("ACTIVE");
            }
        }
        return list;
    }

    @Transactional
    public MaintenancePlan saveMaintenancePlan(MaintenancePlan plan) {
        if (plan == null || plan.getTargetKey() == null || plan.getTargetKey().isBlank()) {
            throw new BizException(400, "维护计划目标大类/设备编号不能为空");
        }
        plan.setTargetKey(plan.getTargetKey().trim());
        if (plan.getCycleDays() != null && plan.getCycleDays() <= 0) {
            throw new BizException(400, "保养周期天数必须大于0");
        }
        // 需求 4.6.7.2：每一种设备大类只能拥有一套维护计划
        if ("MODEL_CATEGORY".equals(plan.getPlanScope())) {
            Optional<MaintenancePlan> existing = maintenanceRepo.findByPlanScopeAndTargetKey("MODEL_CATEGORY", plan.getTargetKey());
            if (existing.isPresent() && (plan.getId() == null || !existing.get().getId().equals(plan.getId()))) {
                throw new BizException("该设备大类已存在维护计划（每种设备大类只能拥有一套维护计划）");
            }
        }
        return maintenanceRepo.save(plan);
    }

    public List<ServiceExperience> listExperiences(String keyword) {
        List<ServiceExperience> all = experienceRepo.findAllByOrderByCreatedAtDesc();
        if (keyword == null || keyword.isBlank()) return all;
        String kw = keyword.toLowerCase();
        return all.stream().filter(x ->
                (x.getTitle() != null && x.getTitle().toLowerCase().contains(kw)) ||
                (x.getEquipmentModel() != null && x.getEquipmentModel().toLowerCase().contains(kw)) ||
                (x.getFaultSymptom() != null && x.getFaultSymptom().toLowerCase().contains(kw)) ||
                (x.getSolution() != null && x.getSolution().toLowerCase().contains(kw))
        ).toList();
    }

    public ServiceExperience saveExperience(ServiceExperience exp) {
        if (exp == null || exp.getTitle() == null || exp.getTitle().isBlank()) {
            throw new BizException(400, "售后经验标题不能为空");
        }
        exp.setTitle(exp.getTitle().trim());
        if (exp.getAuthorName() == null || exp.getAuthorName().isBlank()) {
            exp.setAuthorName(AuthContext.getCurrentRealName());
        }
        return experienceRepo.save(exp);
    }

    // ---- 4.6.8 远程设备状态采集、实时监视、报警与曲线/在线分析 ----
    public List<IotDeviceConfig> listIotConfigs(String equipmentNo, String analysisGroup) {
        if (equipmentNo != null && !equipmentNo.isBlank()) {
            return iotConfigRepo.findByEquipmentNoOrderByIdAsc(equipmentNo.trim());
        }
        if (analysisGroup != null && !analysisGroup.isBlank()) {
            return iotConfigRepo.findByAnalysisGroupOrderByIdAsc(analysisGroup.trim());
        }
        return iotConfigRepo.findAll();
    }

    public IotDeviceConfig saveIotConfig(IotDeviceConfig cfg) {
        if (cfg == null || cfg.getEquipmentNo() == null || cfg.getEquipmentNo().isBlank()) {
            throw new BizException(400, "设备编号不能为空");
        }
        if (cfg.getMeterId() == null || cfg.getMeterId().isBlank()) {
            throw new BizException(400, "表计ID不能为空");
        }
        cfg.setEquipmentNo(cfg.getEquipmentNo().trim());
        cfg.setMeterId(cfg.getMeterId().trim());
        if (cfg.getAlarmMin() != null && cfg.getAlarmMax() != null && cfg.getAlarmMin() > cfg.getAlarmMax()) {
            throw new BizException(400, "报警下限不能大于报警上限");
        }
        if (cfg.getRatio() != null && (!Double.isFinite(cfg.getRatio()) || cfg.getRatio() <= 0)) {
            throw new BizException(400, "变比系数必须大于0");
        }
        cfg.setUpdatedAt(LocalDateTime.now());
        return iotConfigRepo.save(cfg);
    }

    @Transactional
    public IotTelemetry recordTelemetry(Long deviceConfigId, Double value) {
        if (deviceConfigId == null || value == null || !Double.isFinite(value)) {
            throw new BizException(400, "表计配置ID与采集数值不能为空且必须为有效数字");
        }
        IotDeviceConfig cfg = iotConfigRepo.findById(deviceConfigId)
                .orElseThrow(() -> new BizException(400, "表计点位配置不存在"));
        double ratio = (cfg.getRatio() == null || cfg.getRatio() <= 0) ? 1.0 : cfg.getRatio();
        double scaled = value * ratio;
        String unit = cfg.getMeterUnit() == null ? "" : cfg.getMeterUnit();
        boolean alarm = false;
        String alarmMsg = null;
        if (cfg.getAlarmMax() != null && scaled > cfg.getAlarmMax()) {
            alarm = true;
            alarmMsg = cfg.getPointName() + "超过上限(" + scaled + unit + " > " + cfg.getAlarmMax() + ")";
        } else if (cfg.getAlarmMin() != null && scaled < cfg.getAlarmMin()) {
            alarm = true;
            alarmMsg = cfg.getPointName() + "低于下限(" + scaled + unit + " < " + cfg.getAlarmMin() + ")";
        }
        cfg.setLatestValue(scaled);
        cfg.setStatus(alarm ? "ALARM" : "NORMAL");
        cfg.setUpdatedAt(LocalDateTime.now());
        iotConfigRepo.save(cfg);

        IotTelemetry t = new IotTelemetry();
        t.setDeviceConfigId(cfg.getId());
        t.setEquipmentNo(cfg.getEquipmentNo());
        t.setMeterId(cfg.getMeterId());
        t.setMetricType(cfg.getMeterType());
        t.setMetricValue(scaled);
        t.setUnit(unit);
        t.setIsAlarm(alarm);
        t.setAlarmMsg(alarmMsg);
        t.setRecordedAt(LocalDateTime.now());
        return telemetryRepo.save(t);
    }

    public List<IotTelemetry> listRecentAlarms() {
        return telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc();
    }

    public Map<String, Object> getIotAnalytics(String equipmentNo, String granularity) {
        String normGranularity = (granularity == null || granularity.isBlank())
                ? "HOUR" : granularity.trim().toUpperCase();
        if (!"HOUR".equals(normGranularity) && !"DAY".equals(normGranularity)) {
            throw new BizException(400, "不支持的曲线粒度，仅支持 HOUR 或 DAY");
        }
        boolean hasEq = equipmentNo != null && !equipmentNo.isBlank();
        String eqNo = hasEq ? equipmentNo.trim() : null;

        List<IotDeviceConfig> configs = hasEq
                ? iotConfigRepo.findByEquipmentNoOrderByIdAsc(eqNo)
                : iotConfigRepo.findAll();
        List<IotTelemetry> rawSeries = hasEq
                ? telemetryRepo.findByEquipmentNoOrderByRecordedAtAsc(eqNo)
                : telemetryRepo.findTop200ByOrderByRecordedAtDesc().stream()
                        .sorted(Comparator.comparing(IotTelemetry::getRecordedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                        .toList();

        // 按粒度聚合遥测曲线（HOUR 按小时桶、DAY 按天桶）
        DateTimeFormatter bucketFmt = "DAY".equals(normGranularity)
                ? DateTimeFormatter.ofPattern("yyyy-MM-dd")
                : DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
        Map<String, List<IotTelemetry>> buckets = new LinkedHashMap<>();
        for (IotTelemetry t : rawSeries) {
            if (t.getRecordedAt() == null) continue;
            LocalDateTime bucketStart = "DAY".equals(normGranularity)
                    ? t.getRecordedAt().toLocalDate().atStartOfDay()
                    : t.getRecordedAt().truncatedTo(ChronoUnit.HOURS);
            String meter = t.getMeterId() == null ? "UNKNOWN" : t.getMeterId();
            buckets.computeIfAbsent(meter + "|" + bucketStart, k -> new ArrayList<>()).add(t);
        }

        List<Map<String, Object>> aggregatedSeries = new ArrayList<>();
        for (List<IotTelemetry> pts : buckets.values()) {
            IotTelemetry first = pts.get(0);
            LocalDateTime bucketStart = "DAY".equals(normGranularity)
                    ? first.getRecordedAt().toLocalDate().atStartOfDay()
                    : first.getRecordedAt().truncatedTo(ChronoUnit.HOURS);
            DoubleSummaryStatistics stats = pts.stream()
                    .filter(p -> p.getMetricValue() != null)
                    .mapToDouble(IotTelemetry::getMetricValue)
                    .summaryStatistics();
            boolean anyAlarm = pts.stream().anyMatch(p -> Boolean.TRUE.equals(p.getIsAlarm()));
            String latestAlarmMsg = pts.stream()
                    .map(IotTelemetry::getAlarmMsg)
                    .filter(Objects::nonNull)
                    .reduce((a, b) -> b).orElse(null);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("deviceConfigId", first.getDeviceConfigId());
            item.put("equipmentNo", first.getEquipmentNo());
            item.put("meterId", first.getMeterId());
            item.put("metricType", first.getMetricType());
            item.put("metricValue", stats.getCount() > 0 ? Math.round(stats.getAverage() * 100.0) / 100.0 : null);
            item.put("maxValue", stats.getCount() > 0 ? Math.round(stats.getMax() * 100.0) / 100.0 : null);
            item.put("minValue", stats.getCount() > 0 ? Math.round(stats.getMin() * 100.0) / 100.0 : null);
            item.put("sampleCount", pts.size());
            item.put("unit", first.getUnit());
            item.put("isAlarm", anyAlarm);
            item.put("alarmMsg", latestAlarmMsg);
            item.put("recordedAt", bucketStart.toString());
            item.put("bucketLabel", bucketStart.format(bucketFmt));
            aggregatedSeries.add(item);
        }

        // 在线数据分析报表（按当前粒度聚合桶统计平均/最高/最低值及时间桶数）
        Map<String, List<Map<String, Object>>> aggByMeter = aggregatedSeries.stream()
                .collect(Collectors.groupingBy(m -> m.get("meterId") == null ? "UNKNOWN" : String.valueOf(m.get("meterId"))));
        List<Map<String, Object>> reportRows = new ArrayList<>();
        for (IotDeviceConfig cfg : configs) {
            List<Map<String, Object>> pts = aggByMeter.getOrDefault(cfg.getMeterId(), List.of());
            DoubleSummaryStatistics stats = pts.stream()
                    .filter(p -> p.get("metricValue") instanceof Number)
                    .mapToDouble(p -> ((Number) p.get("metricValue")).doubleValue())
                    .summaryStatistics();
            long alarmCnt = pts.stream().filter(p -> Boolean.TRUE.equals(p.get("isAlarm"))).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("equipmentNo", cfg.getEquipmentNo());
            row.put("equipmentName", cfg.getEquipmentName());
            row.put("meterId", cfg.getMeterId());
            row.put("pointName", cfg.getPointName());
            row.put("metricType", cfg.getMeterType());
            row.put("unit", cfg.getMeterUnit());
            row.put("granularity", normGranularity);
            row.put("bucketCount", pts.size());
            row.put("latestValue", cfg.getLatestValue());
            row.put("avgValue", stats.getCount() > 0 ? Math.round(stats.getAverage() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("maxValue", stats.getCount() > 0 ? Math.round(stats.getMax() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("minValue", stats.getCount() > 0 ? Math.round(stats.getMin() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("alarmCount", alarmCnt);
            row.put("status", cfg.getStatus());
            reportRows.add(row);
        }

        List<IotTelemetry> alarms = hasEq
                ? telemetryRepo.findTop50ByEquipmentNoAndIsAlarmTrueOrderByRecordedAtDesc(eqNo)
                : telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("granularity", normGranularity);
        result.put("configs", configs);
        result.put("telemetry", aggregatedSeries);
        result.put("report", reportRows);
        result.put("alarms", alarms);
        return result;
    }
}
