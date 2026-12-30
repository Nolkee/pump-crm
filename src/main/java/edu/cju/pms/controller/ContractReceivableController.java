package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.contract.ContractApprovalNode;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.price.PriceBookItem;
import edu.cju.pms.entity.receivable.ReceivablePayment;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.service.ContractReceivableService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ContractReceivableController {
    private final ContractReceivableService crService;

    public ContractReceivableController(ContractReceivableService crService) {
        this.crService = crService;
    }

    // ---- 4.3 合同管理 ----
    @GetMapping("/contracts")
    public Result<List<SalesContract>> listContracts(@RequestParam(required = false) String keyword) {
        return Result.ok(crService.listContracts(keyword));
    }

    @PostMapping("/contracts")
    @LogOperation(module = "合同管理", action = "录入/更新合同")
    public Result<SalesContract> saveContract(@RequestBody SalesContract c) {
        return Result.ok(crService.saveContract(c));
    }

    @PostMapping("/contracts/{id}/submit-approval")
    @LogOperation(module = "合同管理", action = "提交合同审批流")
    public Result<List<ContractApprovalNode>> submitApproval(@PathVariable Long id,
                                                             @RequestBody(required = false) List<ContractApprovalNode> nodes) {
        return Result.ok(crService.submitContractForApproval(id, nodes));
    }

    @GetMapping("/contracts/{id}/approval-nodes")
    public Result<List<ContractApprovalNode>> getApprovalNodes(@PathVariable Long id) {
        return Result.ok(crService.getApprovalNodes(id));
    }

    @PostMapping("/contracts/{contractId}/approve/{nodeId}")
    @LogOperation(module = "合同管理", action = "审批合同节点")
    public Result<SalesContract> handleApproval(@PathVariable Long contractId,
                                                @PathVariable Long nodeId,
                                                @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.TRUE.equals(body.get("approved"));
        String comment = body.get("comment") == null ? "" : String.valueOf(body.get("comment"));
        return Result.ok(crService.handleApproval(contractId, nodeId, approved, comment));
    }

    @PutMapping("/contracts/{id}/execution")
    @LogOperation(module = "合同执行动态", action = "更新合同执行进度")
    public Result<SalesContract> updateExecution(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = body.get("executionStatus") == null ? null : String.valueOf(body.get("executionStatus"));
        Integer design = toInt(body.get("designProgress"));
        Integer proc = toInt(body.get("procurementProgress"));
        Integer mach = toInt(body.get("machiningProgress"));
        Integer asm = toInt(body.get("assemblyProgress"));
        String note = body.get("executionNote") == null ? null : String.valueOf(body.get("executionNote"));
        return Result.ok(crService.updateExecution(id, status, design, proc, mach, asm, note));
    }

    // ---- 4.4 价格本管理 ----
    @GetMapping("/price-book")
    public Result<List<PriceBookItem>> listPriceBook(@RequestParam(required = false) String department,
                                                     @RequestParam(required = false) String category) {
        return Result.ok(crService.listPriceBook(department, category));
    }

    @PostMapping("/price-book")
    @LogOperation(module = "价格本管理", action = "维护部门价格")
    public Result<PriceBookItem> savePriceBook(@RequestBody PriceBookItem item) {
        return Result.ok(crService.savePriceBook(item));
    }

    @DeleteMapping("/price-book/{id}")
    @LogOperation(module = "价格本管理", action = "删除部门价格")
    public Result<Void> deletePriceBook(@PathVariable Long id) {
        crService.deletePriceBook(id);
        return Result.ok();
    }

    // ---- 4.5 应收账管理 ----
    @GetMapping("/receivables/plans")
    public Result<List<ReceivablePlan>> listPlans(@RequestParam(required = false) Long contractId) {
        return Result.ok(crService.listPlans(contractId));
    }

    @PostMapping("/receivables/plans")
    @LogOperation(module = "应收账管理", action = "维护应收账计划")
    public Result<ReceivablePlan> savePlan(@RequestBody ReceivablePlan plan) {
        return Result.ok(crService.savePlan(plan));
    }

    @GetMapping("/receivables/payments")
    public Result<List<ReceivablePayment>> listPayments(@RequestParam(required = false) Long contractId) {
        return Result.ok(crService.listPayments(contractId));
    }

    @PostMapping("/receivables/payments")
    @LogOperation(module = "应收账管理", action = "录入回款并自动消账")
    public Result<ReceivablePayment> recordPayment(@RequestBody ReceivablePayment payment) {
        return Result.ok(crService.recordPayment(payment));
    }

    @GetMapping("/receivables/analytics")
    public Result<Map<String, Object>> analytics(@RequestParam(defaultValue = "CONTRACT") String dimension) {
        return Result.ok(crService.getReceivableAnalytics(dimension));
    }

    private Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(o)); } catch (Exception e) { return null; }
    }
}
