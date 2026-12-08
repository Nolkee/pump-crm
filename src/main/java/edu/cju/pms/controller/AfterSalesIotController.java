package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.service.*;
import edu.cju.pms.service.AfterSalesIotService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service")
public class AfterSalesIotController {
    private final AfterSalesIotService service;

    public AfterSalesIotController(AfterSalesIotService service) {
        this.service = service;
    }

    // ---- 4.6.1 & 4.6.4 售后工单与执行评价 ----
    @GetMapping("/tickets")
    public Result<List<ServiceTicket>> listTickets(@RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String serviceType) {
        return Result.ok(service.listTickets(status, serviceType));
    }

    @PostMapping("/tickets")
    @LogOperation(module = "售后服务", action = "录入售后工单")
    public Result<ServiceTicket> createTicket(@RequestBody ServiceTicket ticket) {
        return Result.ok(service.createTicket(ticket));
    }

    @PostMapping("/tickets/{id}/approve-warranty")
    @LogOperation(module = "售后服务", action = "无偿三包费用审核")
    public Result<ServiceTicket> approveWarranty(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean freeApproved = Boolean.TRUE.equals(body.get("freeApproved"));
        String assignee = body.get("assigneeName") == null ? null : String.valueOf(body.get("assigneeName"));
        return Result.ok(service.approveWarranty(id, freeApproved, assignee));
    }

    @PostMapping("/tickets/{id}/assign")
    @LogOperation(module = "售后服务", action = "指派售后处理人")
    public Result<ServiceTicket> assignTicket(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(service.assignTicket(id, body.get("assigneeName")));
    }

    @GetMapping("/tickets/{id}/tracks")
    public Result<List<ServiceTrackLog>> listTracks(@PathVariable Long id) {
        return Result.ok(service.listTicketTracks(id));
    }

    @PostMapping("/tickets/{id}/tracks")
    @LogOperation(module = "售后执行", action = "录入售后执行过程")
    public Result<ServiceTrackLog> addTrack(@PathVariable Long id, @RequestBody ServiceTrackLog log) {
        return Result.ok(service.addServiceTrack(id, log));
    }

    @PostMapping("/tickets/{id}/complete")
    @LogOperation(module = "售后执行", action = "完结售后服务并上报片区领导")
    public Result<ServiceTicket> completeTicket(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(service.completeTicket(id, body.get("equipmentNo"), body.get("regionLeaderName")));
    }

    @PostMapping("/tickets/{id}/assign-visit")
    @LogOperation(module = "售后评价", action = "分配回访人员")
    public Result<ServiceTicket> assignVisit(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(service.assignVisit(id, body.get("visitAssigneeName")));
    }

    @PostMapping("/tickets/{id}/evaluate")
    @LogOperation(module = "售后评价", action = "提交客户评价并关闭工单")
    public Result<ServiceTicket> evaluate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer score = body.get("score") == null ? 5 : ((Number) body.get("score")).intValue();
        String comment = body.get("comment") == null ? "" : String.valueOf(body.get("comment"));
        return Result.ok(service.evaluateAndClose(id, score, comment));
    }

    // ---- 4.6.2 / 4.6.3 / 4.6.5 返厂泵与维修进度 ----
    @GetMapping("/return-pumps")
    public Result<List<ReturnPumpRecord>> listReturnPumps(@RequestParam(required = false) String contractCode) {
        return Result.ok(service.listReturnPumps(contractCode));
    }

    @PostMapping("/return-pumps")
    @LogOperation(module = "返厂维修泵", action = "维护返厂/维修泵记录")
    public Result<ReturnPumpRecord> saveReturnPump(@RequestBody ReturnPumpRecord rec) {
        return Result.ok(service.saveReturnPump(rec));
    }

    // ---- 4.6.7 售后 4S 店管理 ----
    @GetMapping("/equipments")
    public Result<List<EquipmentArchive>> listEquipments(@RequestParam(required = false) Long contractId,
                                                         @RequestParam(required = false) String keyword) {
        return Result.ok(service.listEquipments(contractId, keyword));
    }

    @PostMapping("/equipments")
    @LogOperation(module = "售后4S-设备台账", action = "维护设备信息档案")
    public Result<EquipmentArchive> saveEquipment(@RequestBody EquipmentArchive eq) {
        return Result.ok(service.saveEquipment(eq));
    }

    @GetMapping("/maintenance-plans")
    public Result<List<MaintenancePlan>> listPlans(@RequestParam(required = false) String planScope) {
        return Result.ok(service.listMaintenancePlans(planScope));
    }

    @PostMapping("/maintenance-plans")
    @LogOperation(module = "售后4S-保养计划", action = "制定售后维护计划")
    public Result<MaintenancePlan> savePlan(@RequestBody MaintenancePlan plan) {
        return Result.ok(service.saveMaintenancePlan(plan));
    }

    @GetMapping("/experiences")
    public Result<List<ServiceExperience>> listExperiences(@RequestParam(required = false) String keyword) {
        return Result.ok(service.listExperiences(keyword));
    }

    @PostMapping("/experiences")
    @LogOperation(module = "售后4S-经验库", action = "沉淀售后维修经验")
    public Result<ServiceExperience> saveExperience(@RequestBody ServiceExperience exp) {
        return Result.ok(service.saveExperience(exp));
    }

    // ---- 4.6.8 远程设备状态采集与运行监视 ----
    @GetMapping("/iot/configs")
    public Result<List<IotDeviceConfig>> listIotConfigs(@RequestParam(required = false) String equipmentNo,
                                                        @RequestParam(required = false) String analysisGroup) {
        return Result.ok(service.listIotConfigs(equipmentNo, analysisGroup));
    }

    @PostMapping("/iot/configs")
    @LogOperation(module = "远程状态采集", action = "配置设备/表计/点位模型")
    public Result<IotDeviceConfig> saveIotConfig(@RequestBody IotDeviceConfig cfg) {
        return Result.ok(service.saveIotConfig(cfg));
    }

    @PostMapping("/iot/telemetry")
    @LogOperation(module = "远程状态采集", action = "录入/采集遥测数据")
    public Result<IotTelemetry> recordTelemetry(@RequestBody Map<String, Object> body) {
        Long cfgId = ((Number) body.get("deviceConfigId")).longValue();
        Double val = ((Number) body.get("value")).doubleValue();
        return Result.ok(service.recordTelemetry(cfgId, val));
    }

    @GetMapping("/iot/analytics")
    public Result<Map<String, Object>> iotAnalytics(@RequestParam(required = false) String equipmentNo,
                                                    @RequestParam(defaultValue = "HOUR") String granularity) {
        return Result.ok(service.getIotAnalytics(equipmentNo, granularity));
    }
}
