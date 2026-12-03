package cn.cju.pumpcrm;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(20)
class BusinessSeed implements ApplicationRunner {
    private final BusinessDesk desk;
    private final boolean enabled;

    BusinessSeed(BusinessDesk desk, @Value("${app.seed}") boolean enabled) {
        this.desk = desk;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        desk.write(() -> {
            // Mark extension seeding separately from the existing master-data seed.
            if (desk.records.existsByKind("notice") || desk.records.existsByKind("contract")) return null;
            var customer = desk.customers.findAll().stream().filter(c -> c.name.equals("嘉陵水务（演示）")).findFirst();
            if (customer.isEmpty()) return null;
            var pump = desk.products.findAll().stream().filter(p -> p.model.equals("CP-80")).findFirst().orElse(null);
            if (pump == null) return null;
            var manager = actor("M001", true);
            var sales = actor("S001", false);
            var systems = actor("T001", false);
            var now = BusinessDesk.today();
            var client = customer.get();
            create(sales, "visit", null, "name", client.name, "customerId", client.id, "date", now.minusDays(12),
                    "area", "西南片区", "industry", client.industry, "address", client.address, "district", "重庆市北碚区", "note", "参观 CP-80 装配线");
            var opportunity = create(sales, "opportunity", null, "code", "OP-2026-018", "name", "二期泵站设备升级", "customerId", client.id,
                    "contact", "王工", "amount", "35800", "expected", now.plusDays(14), "note", "核对工况和配套设备到货时间");
            act(sales, opportunity, "submit");
            act(manager, opportunity, "share", "regions", List.of(systems.region()));
            act(manager, opportunity, "assign", "assignees", List.of(sales.id(), systems.id()));
            create(sales, "followup", opportunity.id, "date", now.minusDays(2), "note", "确认流量 80 m³/h、扬程 40 m，等待客户回复降库替代方案。");
            var quote = create(sales, "quote", null, "code", "QT-2026-018", "name", "二期泵站设备报价", "opportunityId", opportunity.id);
            create(sales, "quoteLine", quote.id, "category", "PRODUCT", "productId", pump.id, "qty", "2");
            act(sales, quote, "issue");
            create(manager, "inventory", null, "code", "ST-CP80-04", "productId", pump.id, "warehouse", "备货一库",
                    "qty", "2", "lead", "3", "category", "SLOW", "price", "16900", "diameter", "80", "power", "18.5",
                    "flow", "80", "head", "40", "material", "不锈钢", "inlet", "0.2", "outlet", "0.65");
            desk.products.findAll().stream().filter(p -> p.model.equals("MS-45")).findFirst().ifPresent(part ->
                    create(manager, "inventory", null, "code", "ST-MS45-02", "productId", part.id, "warehouse", "备品备件库",
                            "qty", "5", "lead", "2", "category", "SLOW", "price", "800", "diameter", "45", "material", "碳化硅"));

            var contract = create(sales, "contract", null, "code", "HT-2026-024", "name", "一期泵站备件及设备供货",
                    "customerId", client.id, "date", now.minusDays(20), "amount", "35800", "terms", "额定流量 80 m³/h，扬程 40 m，同步交付安装说明。");
            create(sales, "contractLine", contract.id, "productId", pump.id, "qty", "2", "price", "17900",
                    "serial", "CP80-JL-001", "parts", "叶轮组件 IM-80；机械密封 MS-45");
            create(sales, "plan", contract.id, "name", "预付款", "due", now.minusDays(12), "amount", "10740");
            create(sales, "plan", contract.id, "name", "到货款", "due", now.minusDays(2), "amount", "17900");
            create(sales, "plan", contract.id, "name", "验收款", "due", now.plusDays(14), "amount", "7160");
            act(sales, contract, "submit", "approvers", List.of(systems.id(), manager.id()));
            act(systems, contract, "approve", "reason", "已核对设备参数和合同明细。");
            act(manager, contract, "approve", "reason", "应收计划与合同金额一致。");
            create(manager, "receipt", contract.id, "code", "RC-2026-031", "date", now.minusDays(4), "amount", "15000");
            create(manager, "execution", contract.id, "phase", "DESIGN", "date", now.minusDays(10), "progress", "100", "note", "工况参数确认");
            create(manager, "execution", contract.id, "phase", "ASSEMBLY", "date", now.minusDays(2), "progress", "100", "note", "完成装配与出厂检查");
            var equipment = create(manager, "equipment", null, "code", "CP80-JL-001", "name", "一期主循环泵",
                    "parentId", contract.id, "productId", pump.id, "date", now.minusDays(8), "params", "额定流量 80 m³/h",
                    "parts", "机械密封 MS-45，叶轮 IM-80");
            create(manager, "maintenance", null, "name", "CP-80 例行维护", "productId", pump.id, "due", now.plusDays(14),
                    "note", "核对轴承、振动与密封状态", "parts", "机械密封 MS-45", "interval", "30");
            create(manager, "execution", contract.id, "phase", "SHIP", "date", now.minusDays(1), "progress", "100", "note", "一期主循环泵已发运");
            var service = create(sales, "service", null, "code", "SV-2026-009", "name", "一期主循环泵密封检查", "parentId", contract.id,
                    "category", "WARRANTY", "date", now.minusDays(1), "note", "客户反馈密封处有渗漏，申请三包检查。");
            act(manager, service, "dispatch", "handler", systems.id());
            act(manager, service, "warrantyFree");
            create(systems, "serviceLog", service.id, "date", now, "note", "现场复查后建议更换密封组件，已确认在质保范围内。");
            create(systems, "returnPump", service.id, "serial", "CP80-JL-001", "date", now, "tracking", "RF-2026-012", "note", "演示收发货记录");
            create(systems, "repair", service.id, "date", now, "parts", "机械密封 MS-45", "plan", "拆检与复测", "shipment", now.plusDays(3));
            act(systems, service, "complete", "serial", "CP80-JL-001", "resolution", "换件后复测稳定，处理结果已记录。");
            act(manager, service, "callback", "reviewer", sales.id());
            act(sales, service, "review", "score", "5", "evaluation", "复测稳定，客户确认完成。");
            create(manager, "maintenanceLog", equipment.id, "date", now, "fault", "机械密封轻微渗漏", "solution", "换件后进行密封压力复测",
                    "parts", "MS-45", "supplier", "示例配套件厂", "supplierModel", "MS-45");
            create(systems, "knowledge", null, "name", "CP-80 密封渗漏排查", "productId", pump.id,
                    "fault", "运行时密封区域可见少量渗漏", "solution", "核对装配面与工况，按设备手册执行换件和复测流程");
            var notice = create(manager, "notice", null, "code", "NT-2026-011", "name", "CP 系列售后培训安排",
                    "category", "TRAINING", "date", now, "note", "本周培训包括密封检查、出厂装箱单核对及维修记录填写。");
            act(manager, notice, "publish");
            var space = create(manager, "space", null, "code", "JL-PUMP", "name", "嘉陵一期泵房", "customerId", client.id);
            var meter = create(manager, "meterType", null, "code", "FM-02", "name", "流量表", "unit", "m³/h", "properties", "采样周期 60 s，标称量程 0–120");
            var point = create(manager, "point", null, "code", "FLOW", "name", "循环流量", "parentId", equipment.id, "spaceId", space.id,
                    "meterTypeId", meter.id, "unit", "m³/h", "category", "REAL", "factor", "1", "low", "65", "high", "90");
            var virtual = create(manager, "point", null, "code", "FLOW-ADJ", "name", "校正流量", "parentId", equipment.id, "spaceId", space.id,
                    "meterTypeId", meter.id, "unit", "m³/h", "category", "VIRTUAL", "formula", "FLOW:0.95");
            for (int i = 0; i < 5; i++) create(manager, "reading", point.id, "timestamp", now.atTime(8+i, 0), "value", 72 + i * 5);
            create(manager, "analysisModel", null, "code", "AM-JL-01", "name", "嘉陵一期流量趋势", "parentId", equipment.id,
                    "pointIds", List.of(point.id, virtual.id));
            create(manager, "expert", null, "name", "流量偏高复核", "parentId", equipment.id, "date", now,
                    "note", "演示诊断记录：建议结合泵房现场工况复核数据。", "source", "DEMO-ANALYSIS-01");
            return null;
        });
    }
    private BusinessDesk.Actor actor(String code, boolean manager) {
        var person = desk.employees.findByCode(code).orElseThrow();
        return new BusinessDesk.Actor(person.id, person.regionId, manager);
    }
    private BusinessRecord create(BusinessDesk.Actor actor, String kind, Long parent, Object... pairs) {
        return desk.save(kind, null, parent, new BusinessDesk.Edit(null, fields(pairs)), actor);
    }
    private void act(BusinessDesk.Actor actor, BusinessRecord row, String action, Object... pairs) {
        desk.perform(row, action, new BusinessDesk.Action(row.version, fields(pairs)), actor);
    }
    private Map<String, Object> fields(Object... pairs) {
        var map = new LinkedHashMap<String, Object>();
        for (int index = 0; index < pairs.length; index += 2) map.put((String) pairs[index], pairs[index + 1]);
        return map;
    }
}
