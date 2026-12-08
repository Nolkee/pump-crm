package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.office.CompanyNotice;
import edu.cju.pms.entity.office.EmployeeWhereabouts;
import edu.cju.pms.entity.office.WeeklyReport;
import edu.cju.pms.service.OfficeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/office")
public class OfficeController {
    private final OfficeService officeService;

    public OfficeController(OfficeService officeService) {
        this.officeService = officeService;
    }

    // ---- 4.7 公司信息发布管理 ----
    @GetMapping("/notices")
    public Result<List<CompanyNotice>> listNotices(@RequestParam(required = false) String category,
                                                   @RequestParam(required = false) String keyword) {
        return Result.ok(officeService.listNotices(category, keyword));
    }

    @PostMapping("/notices")
    @LogOperation(module = "公司信息发布", action = "发布公司信息")
    public Result<CompanyNotice> saveNotice(@RequestBody CompanyNotice n) {
        return Result.ok(officeService.saveNotice(n));
    }

    @GetMapping("/notices/{id}")
    public Result<CompanyNotice> viewNotice(@PathVariable Long id) {
        return Result.ok(officeService.viewNotice(id));
    }

    @DeleteMapping("/notices/{id}")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        officeService.deleteNotice(id);
        return Result.ok();
    }

    // ---- 4.8.1 去向管理 ----
    @GetMapping("/whereabouts")
    public Result<List<EmployeeWhereabouts>> listWhereabouts() {
        return Result.ok(officeService.listWhereabouts());
    }

    @PostMapping("/whereabouts")
    @LogOperation(module = "日常管理-去向", action = "更新人员去向")
    public Result<EmployeeWhereabouts> saveWhereabouts(@RequestBody EmployeeWhereabouts w) {
        return Result.ok(officeService.saveWhereabouts(w));
    }

    // ---- 4.8.2 周报管理 ----
    @GetMapping("/weekly-reports")
    public Result<List<WeeklyReport>> listReports(@RequestParam(defaultValue = "false") boolean mineOnly) {
        return Result.ok(officeService.listWeeklyReports(mineOnly));
    }

    @PostMapping("/weekly-reports")
    @LogOperation(module = "日常管理-周报", action = "填报工作周报")
    public Result<WeeklyReport> saveReport(@RequestBody WeeklyReport r) {
        return Result.ok(officeService.saveWeeklyReport(r));
    }

    @PostMapping("/weekly-reports/{id}/review")
    @LogOperation(module = "日常管理-周报", action = "领导批阅周报")
    public Result<WeeklyReport> reviewReport(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(officeService.reviewWeeklyReport(id, body.get("leaderComment")));
    }
}
