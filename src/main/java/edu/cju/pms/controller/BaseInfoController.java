package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.base.*;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.service.BaseInfoService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/base")
public class BaseInfoController {
    private final BaseInfoService baseService;

    public BaseInfoController(BaseInfoService baseService) {
        this.baseService = baseService;
    }

    // ---- 4.1.1 客户管理 ----
    @GetMapping("/customers")
    public Result<List<Customer>> listCustomers(@RequestParam(required = false) String keyword) {
        return Result.ok(baseService.listCustomers(keyword));
    }

    @PostMapping("/customers")
    @LogOperation(module = "基本信息-客户", action = "保存客户档案")
    public Result<Customer> saveCustomer(@RequestBody Customer c) {
        return Result.ok(baseService.saveCustomer(c));
    }

    @DeleteMapping("/customers/{id}")
    @LogOperation(module = "基本信息-客户", action = "删除客户")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        baseService.deleteCustomer(id);
        return Result.ok();
    }

    @GetMapping("/customers/{id}/detail")
    public Result<Map<String, Object>> customerDetail(@PathVariable Long id) {
        return Result.ok(baseService.getCustomerDetail(id));
    }

    @PostMapping("/contacts")
    @LogOperation(module = "基本信息-关键人物", action = "保存客户关键人物")
    public Result<CustomerContact> saveContact(@RequestBody CustomerContact contact) {
        return Result.ok(baseService.saveContact(contact));
    }

    @DeleteMapping("/contacts/{id}")
    public Result<Void> deleteContact(@PathVariable Long id) {
        baseService.deleteContact(id);
        return Result.ok();
    }

    // ---- 4.1.2 团队信息管理 ----
    @GetMapping("/regions")
    public Result<List<SalesRegion>> listRegions() {
        return Result.ok(baseService.listRegions());
    }

    @PostMapping("/regions")
    @LogOperation(module = "基本信息-片区", action = "保存销售片区")
    public Result<SalesRegion> saveRegion(@RequestBody SalesRegion r) {
        return Result.ok(baseService.saveRegion(r));
    }

    @DeleteMapping("/regions/{id}")
    public Result<Void> deleteRegion(@PathVariable Long id) {
        baseService.deleteRegion(id);
        return Result.ok();
    }

    @GetMapping("/staff")
    public Result<List<SysUser>> listStaff() {
        return Result.ok(baseService.listStaff());
    }

    @PostMapping("/staff")
    @LogOperation(module = "基本信息-团队", action = "保存营销人员")
    public Result<SysUser> saveStaff(@RequestBody SysUser u) {
        return Result.ok(baseService.saveStaff(u));
    }

    @PostMapping("/staff/transfer")
    @LogOperation(module = "基本信息-片区调动", action = "批量调动营销人员")
    public Result<List<RegionTransferLog>> transferStaff(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Number> rawIds = (List<Number>) body.get("userIds");
        List<Long> userIds = rawIds == null ? List.of() : rawIds.stream().map(Number::longValue).toList();
        Long targetRegionId = ((Number) body.get("targetRegionId")).longValue();
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        return Result.ok(baseService.batchTransferStaff(userIds, targetRegionId, reason));
    }

    @GetMapping("/staff/transfers")
    public Result<List<RegionTransferLog>> listTransferLogs() {
        return Result.ok(baseService.listTransferLogs());
    }

    // ---- 4.1.3 产品管理 & 4.2.3/4.2.5/4.6.6 库存与降库 ----
    @GetMapping("/products")
    public Result<List<Product>> listProducts(@RequestParam(required = false) String category,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(baseService.listProducts(category, keyword));
    }

    @PostMapping("/products")
    @LogOperation(module = "基本信息-产品", action = "保存产品信息")
    public Result<Product> saveProduct(@RequestBody Product p) {
        return Result.ok(baseService.saveProduct(p));
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        baseService.deleteProduct(id);
        return Result.ok();
    }

    @GetMapping("/products/stagnant")
    public Result<List<Product>> searchStagnant(
            @RequestParam(required = false) Double minCaliber,
            @RequestParam(required = false) Double maxCaliber,
            @RequestParam(required = false) Double minPower,
            @RequestParam(required = false) Double maxPower,
            @RequestParam(required = false) Double minFlow,
            @RequestParam(required = false) Double maxFlow,
            @RequestParam(required = false) Double minHead,
            @RequestParam(required = false) Double maxHead,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) Double minInlet,
            @RequestParam(required = false) Double maxOutlet,
            @RequestParam(defaultValue = "false") boolean includeCleared,
            @RequestParam(required = false) String category) {
        return Result.ok(baseService.searchStagnantProducts(
                minCaliber, maxCaliber, minPower, maxPower, minFlow, maxFlow,
                minHead, maxHead, material, minInlet, maxOutlet, includeCleared, category));
    }

    @PutMapping("/products/{id}/stagnant-price")
    @LogOperation(module = "销售降库", action = "调整呆滞产品价格")
    public Result<Product> updateStagnantPrice(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal price = new BigDecimal(String.valueOf(body.get("stagnantPrice")));
        return Result.ok(baseService.updateStagnantPrice(id, price));
    }

    @PostMapping("/products/{id}/clear")
    @LogOperation(module = "销售降库", action = "锁定呆滞产品降库")
    public Result<Product> clearStagnant(@PathVariable Long id) {
        return Result.ok(baseService.clearStagnantProduct(id));
    }
}
