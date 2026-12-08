package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.sales.*;
import edu.cju.pms.service.SalesBusinessService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final SalesBusinessService salesService;

    public SalesController(SalesBusinessService salesService) {
        this.salesService = salesService;
    }

    // ---- 4.2.1 客户来访 ----
    @GetMapping("/visits")
    public Result<List<CustomerVisit>> listVisits(@RequestParam(required = false) String keyword) {
        return Result.ok(salesService.listVisits(keyword));
    }

    @PostMapping("/visits")
    @LogOperation(module = "销售管理-来访", action = "登记客户来访")
    public Result<CustomerVisit> saveVisit(@RequestBody CustomerVisit v) {
        return Result.ok(salesService.saveVisit(v));
    }

    @DeleteMapping("/visits/{id}")
    public Result<Void> deleteVisit(@PathVariable Long id) {
        salesService.deleteVisit(id);
        return Result.ok();
    }

    // ---- 4.2.2 销售机会 ----
    @GetMapping("/opportunities")
    public Result<List<SalesOpportunity>> listOpps(@RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String keyword) {
        return Result.ok(salesService.listOpportunities(status, keyword));
    }

    @PostMapping("/opportunities")
    @LogOperation(module = "销售管理-商机", action = "登记/编辑销售机会")
    public Result<SalesOpportunity> saveOpp(@RequestBody SalesOpportunity opp) {
        return Result.ok(salesService.saveOpportunity(opp));
    }

    @DeleteMapping("/opportunities/{id}")
    @LogOperation(module = "销售管理-商机", action = "删除销售机会")
    public Result<Void> deleteOpp(@PathVariable Long id) {
        salesService.deleteOpportunity(id);
        return Result.ok();
    }

    @PostMapping("/opportunities/{id}/submit")
    @LogOperation(module = "销售管理-商机", action = "提交销售机会")
    public Result<SalesOpportunity> submitOpp(@PathVariable Long id) {
        return Result.ok(salesService.submitOpportunity(id));
    }

    @PostMapping("/opportunities/{id}/transfer")
    @LogOperation(module = "销售管理-商机", action = "跨片区传递机会")
    public Result<SalesOpportunity> transferOpp(@PathVariable Long id, @RequestBody Map<String, List<String>> body) {
        return Result.ok(salesService.transferRegions(id, body.get("regionNames")));
    }

    @PostMapping("/opportunities/{id}/assign")
    @LogOperation(module = "销售管理-商机", action = "分配跟踪员工")
    public Result<SalesOpportunity> assignOpp(@PathVariable Long id, @RequestBody Map<String, List<String>> body) {
        return Result.ok(salesService.assignStaff(id, body.get("staffNames")));
    }

    @PostMapping("/opportunities/{id}/close")
    @LogOperation(module = "销售管理-商机", action = "关闭销售机会")
    public Result<SalesOpportunity> closeOpp(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(salesService.closeOpportunity(id, body.get("reason")));
    }

    @GetMapping("/opportunities/{id}/tracks")
    public Result<List<OpportunityTrack>> listTracks(@PathVariable Long id) {
        return Result.ok(salesService.listTracks(id));
    }

    @PostMapping("/opportunities/{id}/tracks")
    @LogOperation(module = "销售管理-机会跟踪", action = "录入跟踪记录")
    public Result<OpportunityTrack> addTrack(@PathVariable Long id, @RequestBody OpportunityTrack track) {
        return Result.ok(salesService.addTrack(id, track));
    }

    // ---- 4.2.4 销售报价 ----
    @GetMapping("/quotes")
    public Result<List<SalesQuote>> listQuotes() {
        return Result.ok(salesService.listQuotes());
    }

    @PostMapping("/quotes")
    @LogOperation(module = "销售管理-报价", action = "生成销售报价单")
    public Result<SalesQuote> saveQuote(@RequestBody SalesQuote q) {
        return Result.ok(salesService.saveQuote(q));
    }

    @DeleteMapping("/quotes/{id}")
    public Result<Void> deleteQuote(@PathVariable Long id) {
        salesService.deleteQuote(id);
        return Result.ok();
    }

    // ---- 4.2.6 投标管理 ----
    @GetMapping("/bids")
    public Result<List<BidRecord>> listBids() {
        return Result.ok(salesService.listBids());
    }

    @PostMapping("/bids")
    @LogOperation(module = "销售管理-投标", action = "创建投标申请")
    public Result<BidRecord> saveBid(@RequestBody BidRecord b) {
        return Result.ok(salesService.saveBid(b));
    }

    @PostMapping("/bids/{id}/approve")
    @LogOperation(module = "销售管理-投标", action = "审批投标文件")
    public Result<BidRecord> approveBid(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.TRUE.equals(body.get("approved"));
        String comment = body.get("comment") == null ? "" : String.valueOf(body.get("comment"));
        return Result.ok(salesService.approveBid(id, approved, comment));
    }

    @PostMapping("/bids/{id}/summarize")
    @LogOperation(module = "销售管理-投标", action = "投标总结归档")
    public Result<BidRecord> summarizeBid(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(salesService.summarizeBid(id, body.get("bidResult"), body.get("summary")));
    }
}
