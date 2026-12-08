package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.service.*;
import edu.cju.pms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AfterSalesIotService {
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
        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode("AS-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }
        if (ticket.getContractId() != null) {
            SalesContract c = contractRepo.findById(ticket.getContractId()).orElse(null);
            if (c != null) {
                ticket.setContractCode(c.getContractCode());
                ticket.setCustomerId(c.getCustomerId());
                ticket.setCustomerName(c.getCustomerName());
            }
        }
        if (ticket.getCreatorName() == null || ticket.getCreatorName().isBlank()) {
            ticket.setCreatorName(AuthContext.getCurrentRealName());
        }
        // 需求 4.6.1：选择“无偿三包”时需通过流程审核确定是否收费
        if ("FREE_WARRANTY".equals(ticket.getServiceType())) {
            ticket.setWarrantyApprovalStatus("PENDING");
            ticket.setStatus("PENDING_APPROVAL");
        } else {
            ticket.setWarrantyApprovalStatus("NOT_REQUIRED");
            ticket.setStatus((ticket.getAssigneeName() != null && !ticket.getAssigneeName().isBlank()) ? "ASSIGNED" : "PENDING_APPROVAL");
        }
        return ticketRepo.save(ticket);
    }

    @Transactional
    public ServiceTicket approveWarranty(Long id, boolean freeApproved, String assigneeName) {
        ServiceTicket t = ticketRepo.findById(id).orElseThrow(() -> new BizException("售后工单不存在"));
        t.setWarrantyApprovalStatus(freeApproved ? "APPROVED_FREE" : "REJECTED_CHARGE");
        if (!freeApproved) {
            t.setServiceType("PAID_SERVICE");
        }
        if (assigneeName != null && !assigneeName.isBlank()) {
            t.setAssigneeName(assigneeName);
        }
        t.setStatus("ASSIGNED");
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket assignTicket(Long id, String assigneeName) {
        ServiceTicket t = ticketRepo.findById(id).orElseThrow(() -> new BizException("售后工单不存在"));
        t.setAssigneeName(assigneeName);
        if ("PENDING_APPROVAL".equals(t.getStatus())) t.setStatus("ASSIGNED");
        return ticketRepo.save(t);
    }

    public List<ServiceTrackLog> listTicketTracks(Long ticketId) {
        return trackRepo.findByTicketIdOrderByLogTimeDesc(ticketId);
    }

    @Transactional
    public ServiceTrackLog addServiceTrack(Long ticketId, ServiceTrackLog log) {
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException("售后工单不存在"));
        log.setTicketId(ticketId);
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
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException("售后工单不存在"));
        if (equipmentNo != null && !equipmentNo.isBlank()) {
            t.setEquipmentNo(equipmentNo);
            equipmentRepo.findByEquipmentNo(equipmentNo).ifPresent(eq -> t.setEquipmentModel(eq.getModelCode()));
        }
        t.setRegionLeaderName(regionLeaderName == null || regionLeaderName.isBlank() ? "张明远" : regionLeaderName);
        t.setStatus("COMPLETED");
        t.setCompletedAt(LocalDateTime.now());
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket assignVisit(Long ticketId, String visitAssigneeName) {
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException("售后工单不存在"));
        t.setVisitAssigneeName(visitAssigneeName);
        t.setStatus("VISIT_ASSIGNED");
        return ticketRepo.save(t);
    }

    @Transactional
    public ServiceTicket evaluateAndClose(Long ticketId, Integer score, String comment) {
        ServiceTicket t = ticketRepo.findById(ticketId).orElseThrow(() -> new BizException("售后工单不存在"));
        t.setEvaluationScore(score == null ? 5 : Math.max(1, Math.min(5, score)));
        t.setEvaluationComment(comment);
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
        if (exp.getAuthorName() == null || exp.getAuthorName().isBlank()) {
            exp.setAuthorName(AuthContext.getCurrentRealName());
        }
        return experienceRepo.save(exp);
    }

    // ---- 4.6.8 远程设备状态采集、实时监视、报警与曲线/在线分析 ----
    public List<IotDeviceConfig> listIotConfigs(String equipmentNo, String analysisGroup) {
        if (equipmentNo != null && !equipmentNo.isBlank()) {
            return iotConfigRepo.findByEquipmentNoOrderByIdAsc(equipmentNo);
        }
        if (analysisGroup != null && !analysisGroup.isBlank()) {
            return iotConfigRepo.findByAnalysisGroupOrderByIdAsc(analysisGroup);
        }
        return iotConfigRepo.findAll();
    }

    public IotDeviceConfig saveIotConfig(IotDeviceConfig cfg) {
        cfg.setUpdatedAt(LocalDateTime.now());
        return iotConfigRepo.save(cfg);
    }

    @Transactional
    public IotTelemetry recordTelemetry(Long deviceConfigId, Double value) {
        IotDeviceConfig cfg = iotConfigRepo.findById(deviceConfigId)
                .orElseThrow(() -> new BizException("表计点位配置不存在"));
        double scaled = value * (cfg.getRatio() == null ? 1.0 : cfg.getRatio());
        boolean alarm = false;
        String alarmMsg = null;
        if (cfg.getAlarmMax() != null && scaled > cfg.getAlarmMax()) {
            alarm = true;
            alarmMsg = cfg.getPointName() + "超过上限(" + scaled + cfg.getMeterUnit() + " > " + cfg.getAlarmMax() + ")";
        } else if (cfg.getAlarmMin() != null && scaled < cfg.getAlarmMin()) {
            alarm = true;
            alarmMsg = cfg.getPointName() + "低于下限(" + scaled + cfg.getMeterUnit() + " < " + cfg.getAlarmMin() + ")";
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
        t.setUnit(cfg.getMeterUnit());
        t.setIsAlarm(alarm);
        t.setAlarmMsg(alarmMsg);
        t.setRecordedAt(LocalDateTime.now());
        return telemetryRepo.save(t);
    }

    public List<IotTelemetry> listRecentAlarms() {
        return telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc();
    }

    public Map<String, Object> getIotAnalytics(String equipmentNo, String granularity) {
        List<IotDeviceConfig> configs = (equipmentNo != null && !equipmentNo.isBlank())
                ? iotConfigRepo.findByEquipmentNoOrderByIdAsc(equipmentNo)
                : iotConfigRepo.findAll();
        List<IotTelemetry> series = (equipmentNo != null && !equipmentNo.isBlank())
                ? telemetryRepo.findByEquipmentNoOrderByRecordedAtAsc(equipmentNo)
                : telemetryRepo.findTop200ByOrderByRecordedAtDesc();

        // 在线数据分析报表（按点位汇总平均/最高/最低值）
        Map<String, List<IotTelemetry>> byMeter = series.stream()
                .collect(Collectors.groupingBy(t -> t.getMeterId() == null ? "UNKNOWN" : t.getMeterId()));
        List<Map<String, Object>> reportRows = new ArrayList<>();
        for (IotDeviceConfig cfg : configs) {
            List<IotTelemetry> pts = byMeter.getOrDefault(cfg.getMeterId(), List.of());
            DoubleSummaryStatistics stats = pts.stream()
                    .filter(p -> p.getMetricValue() != null)
                    .mapToDouble(IotTelemetry::getMetricValue)
                    .summaryStatistics();
            long alarmCnt = pts.stream().filter(p -> Boolean.TRUE.equals(p.getIsAlarm())).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("equipmentNo", cfg.getEquipmentNo());
            row.put("equipmentName", cfg.getEquipmentName());
            row.put("meterId", cfg.getMeterId());
            row.put("pointName", cfg.getPointName());
            row.put("metricType", cfg.getMeterType());
            row.put("unit", cfg.getMeterUnit());
            row.put("latestValue", cfg.getLatestValue());
            row.put("avgValue", stats.getCount() > 0 ? Math.round(stats.getAverage() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("maxValue", stats.getCount() > 0 ? Math.round(stats.getMax() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("minValue", stats.getCount() > 0 ? Math.round(stats.getMin() * 100.0) / 100.0 : cfg.getLatestValue());
            row.put("alarmCount", alarmCnt);
            row.put("status", cfg.getStatus());
            reportRows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("granularity", granularity == null ? "HOUR" : granularity);
        result.put("configs", configs);
        result.put("telemetry", series);
        result.put("report", reportRows);
        result.put("alarms", telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc());
        return result;
    }
}
