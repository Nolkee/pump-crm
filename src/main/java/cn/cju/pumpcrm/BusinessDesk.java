package cn.cju.pumpcrm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.function.Supplier;

@Service
class BusinessDesk {
    record Field(String key, String label, String type, boolean required, Map<String, String> options) {}
    record Kind(String title, String group, String mode, List<Field> fields, List<String> children, boolean files) {}
    record Actor(long id, long region, boolean manager) {}
    record Edit(Long version, Map<String, Object> fields) {}
    record Action(Long version, Map<String, Object> fields) {}
    record View(long id, long version, String kind, String state, Long parentId, long ownerId,
                LocalDate createdOn, Map<String, Object> fields, boolean editable, List<String> actions) {}

    final Map<String, Kind> schema;
    final BusinessRepository records;
    final BusinessFileRepository files;
    final EmployeeRepository employees;
    final RegionRepository regions;
    final CustomerRepository customers;
    final ProductRepository products;
    final PriceRepository prices;
    final TransactionTemplate tx;
    final CurrentUser users;

    BusinessDesk(ObjectMapper json, BusinessRepository records, BusinessFileRepository files, EmployeeRepository employees,
                 RegionRepository regions, CustomerRepository customers, ProductRepository products, PriceRepository prices,
                 TransactionTemplate tx, CurrentUser users) throws IOException {
        try (var source = new ClassPathResource("business-schema.json").getInputStream()) {
            schema = Collections.unmodifiableMap(json.readValue(source, new TypeReference<>() {}));
        }
        this.records = records;
        this.files = files;
        this.employees = employees;
        this.regions = regions;
        this.customers = customers;
        this.products = products;
        this.prices = prices;
        this.tx = tx;
        this.users = users;
    }

    // Serialize workspace writes in the single course application instance, including commit.
    synchronized <T> T write(Supplier<T> work) { return tx.execute(status -> work.get()); }
    static LocalDate today() { return LocalDate.now(ZoneId.of("Asia/Shanghai")); }
    Actor actor(Authentication auth) {
        var identity = users.identify(auth);
        return new Actor(identity.employeeId(), Crud.require(employees, identity.employeeId()).regionId, identity.manager());
    }
    Kind kind(String key) {
        var result = schema.get(key);
        if (result == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "业务类型不存在");
        return result;
    }

    static ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    static ResponseStatusException conflict(String message) { return new ResponseStatusException(HttpStatus.CONFLICT, message); }
    static void allowed(boolean condition) {
        if (!condition) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "当前账号无权执行此操作");
    }
    static void check(boolean condition, String message) { if (!condition) throw bad(message); }
    static void state(boolean condition, String message) { if (!condition) throw conflict(message); }
    static String str(Object value) { return value == null ? "" : value.toString().strip(); }
    static Long id(Object value) {
        if (str(value).isEmpty()) return null;
        try { return new BigDecimal(str(value)).longValueExact(); }
        catch (ArithmeticException | NumberFormatException ex) { throw bad("关联编号格式无效"); }
    }
    static BigDecimal amount(Object value) {
        try { return new BigDecimal(str(value)); }
        catch (NumberFormatException ex) { throw bad("数值格式不正确"); }
    }
    static LocalDate date(Object value) {
        try { return LocalDate.parse(str(value)); }
        catch (DateTimeException ex) { throw bad("日期格式不正确"); }
    }
    static LocalDateTime timestamp(Object value) {
        try { return LocalDateTime.parse(str(value)); }
        catch (DateTimeException ex) { throw bad("时间格式不正确"); }
    }
    static String text(Map<String, Object> values, String key, int max) {
        String value = str(values.get(key));
        check(!value.isEmpty() && value.length() <= max, "请填写有效的 " + key);
        return value;
    }
    static List<Long> ids(Object value) {
        if (!(value instanceof List<?> list) || list.size() > 100) throw bad("请选择有效的记录");
        var result = new LinkedHashSet<Long>();
        for (var item : list) {
            Long number = id(item);
            check(number != null && number > 0, "请选择有效的记录");
            result.add(number);
        }
        return List.copyOf(result);
    }
    static List<Long> linked(BusinessRecord row, String key) {
        return row.fields.containsKey(key) ? ids(row.fields.get(key)) : List.of();
    }
    static boolean oneOf(String state, String... states) { return Arrays.asList(states).contains(state); }
    BusinessRecord get(long id) { return Crud.require(records, id); }
    BusinessRecord ref(String kind, Object value) {
        Long number = id(value);
        check(number != null, "缺少关联记录");
        var row = get(number);
        check(row.kind.equals(kind), "关联记录类型不正确");
        return row;
    }

    boolean visible(BusinessRecord row, Actor actor) {
        if (actor.manager()) return true;
        if (row.ownerId == actor.id() && !row.kind.equals("inventory")) return true;
        if (kind(row.kind).mode.equals("child")) {
            var parent = get(row.parentId);
            if (oneOf(row.kind, "plan", "receipt")) {
                return parent.ownerId == actor.id() || linked(parent, "approvers").contains(actor.id());
            }
            return visible(parent, actor);
        }
        return switch (row.kind) {
            case "notice" -> row.state.equals("PUBLISHED");
            case "opportunity" -> !row.state.equals("DRAFT") &&
                    (linked(row, "regions").contains(actor.region()) || linked(row, "assignees").contains(actor.id())
                        || Objects.equals(id(row.fields.get("origin")), actor.region()));
            case "bid", "contract" -> linked(row, "approvers").contains(actor.id()) ||
                    row.kind.equals("contract") && row.state.equals("ACTIVE");
            case "quote" -> row.state.equals("ISSUED");
            case "service" -> Objects.equals(id(row.fields.get("handler")), actor.id())
                    || Objects.equals(id(row.fields.get("reviewer")), actor.id());
            case "inventory" -> row.state.equals("ACTIVE") && (row.fields.get("reservedBy") == null
                    || Objects.equals(id(row.fields.get("reservedBy")), actor.id()));
            default -> true;
        };
    }
    boolean editable(BusinessRecord row, Actor actor) {
        boolean owner = actor.manager() || row.ownerId == actor.id();
        return switch (kind(row.kind).mode) {
            case "flow" -> owner && oneOf(row.state, "DRAFT", "REJECTED");
            case "manager" -> actor.manager() && (!row.kind.equals("inventory") || row.fields.get("reservedBy") == null)
                    && !(row.state.equals("DONE") && row.kind.equals("maintenance"));
            case "child" -> childWrite(row.kind, get(row.parentId), actor) && !oneOf(row.kind, "followup", "serviceLog", "reading", "maintenanceLog");
            default -> owner;
        };
    }
    boolean childWrite(String child, BusinessRecord parent, Actor actor) {
        if (!visible(parent, actor)) return false;
        boolean owner = actor.manager() || parent.ownerId == actor.id();
        return switch (child) {
            case "followup" -> parent.state.equals("TRACKING") && (actor.manager() || linked(parent, "assignees").contains(actor.id()));
            case "quoteLine", "contractLine" -> owner && oneOf(parent.state, "DRAFT", "REJECTED");
            case "plan" -> owner && oneOf(parent.state, "DRAFT", "REJECTED") || actor.manager() && parent.state.equals("ACTIVE");
            case "receipt", "execution" -> actor.manager() && parent.state.equals("ACTIVE");
            case "serviceLog" -> parent.state.equals("IN_PROGRESS") && handler(parent, actor);
            case "repair", "returnPump" -> (actor.manager() || handler(parent, actor)) && !oneOf(parent.state, "CLOSED", "REJECTED");
            case "maintenanceLog", "reading" -> actor.manager();
            default -> false;
        };
    }
    private boolean handler(BusinessRecord row, Actor actor) {
        return Objects.equals(id(row.fields.get("handler")), actor.id());
    }
    List<String> actions(BusinessRecord row, Actor actor) {
        boolean owner = row.ownerId == actor.id() || actor.manager();
        boolean manager = actor.manager();
        var list = new ArrayList<String>();
        switch (row.kind) {
            case "opportunity" -> {
                if (owner && row.state.equals("DRAFT")) list.add("submit");
                if (manager && oneOf(row.state, "SUBMITTED", "TRACKING")) list.addAll(List.of("share", "assign", "close"));
                if (row.state.equals("TRACKING") && linked(row, "assignees").contains(actor.id())) list.add("end");
            }
            case "inventory" -> {
                if (row.state.equals("ACTIVE") && "SLOW".equals(row.fields.get("category"))) {
                    if (row.fields.get("reservedBy") == null && amount(row.fields.get("qty")).signum() > 0) list.add("reserve");
                    else if (manager || Objects.equals(id(row.fields.get("reservedBy")), actor.id())) list.add("release");
                }
            }
            case "quote" -> { if (owner && row.state.equals("DRAFT")) list.add("issue"); }
            case "contract", "bid" -> {
                if (owner && oneOf(row.state, "DRAFT", "REJECTED")) list.add("submit");
                if (row.state.equals("PENDING") && activeApprover(row, actor)) list.addAll(List.of("approve", "reject"));
                if (row.kind.equals("bid") && owner && row.state.equals("APPROVED")) list.add("bidResult");
            }
            case "service" -> {
                if (manager && row.state.equals("DRAFT")) list.add("dispatch");
                if (manager && row.state.equals("WARRANTY")) list.addAll(List.of("warrantyFree", "warrantyPaid"));
                if (handler(row, actor) && row.state.equals("IN_PROGRESS")) list.add("complete");
                if (manager && row.state.equals("COMPLETED")) list.add("callback");
                if (row.state.equals("CALLBACK") && Objects.equals(id(row.fields.get("reviewer")), actor.id())) list.add("review");
            }
            case "maintenance" -> { if (manager && row.state.equals("ACTIVE")) list.add("maintained"); }
            case "notice" -> {
                if (manager && row.state.equals("DRAFT")) list.add("publish");
                if (manager && row.state.equals("PUBLISHED")) list.add("withdraw");
            }
            default -> {}
        }
        return List.copyOf(list);
    }
    private boolean activeApprover(BusinessRecord row, Actor actor) {
        List<Long> list = linked(row, "approvers");
        int index = Integer.parseInt(str(row.fields.get("step")));
        return index < list.size() && list.get(index) == actor.id();
    }

    View view(BusinessRecord row, Actor actor) {
        var fields = new LinkedHashMap<>(row.fields);
        if (row.kind.equals("inventory")) {
            fields.remove("reservedBy");
            fields.put("reserved", row.fields.get("reservedBy") != null);
        }
        if (row.kind.equals("point") && fields.get("latest") != null) {
            fields.put("alarm", alarm(row, amount(fields.get("latest"))));
        }
        return new View(row.id, row.version, row.kind, row.state, row.parentId, row.ownerId, row.createdOn,
                fields, editable(row, actor), actions(row, actor));
    }

    BusinessRecord save(String type, BusinessRecord row, Long parentId, Edit input, Actor actor) {
        var definition = kind(type);
        var fields = input.fields == null ? Map.<String, Object>of() : input.fields;
        boolean creating = row == null;
        if (creating) {
            row = new BusinessRecord();
            row.kind = type;
            row.ownerId = actor.id();
            row.createdOn = today();
            row.state = definition.mode.equals("flow") ? "DRAFT" : "ACTIVE";
            if (definition.mode.equals("child")) {
                check(parentId != null, "请先打开业务主单");
                var parent = get(parentId);
                check(Optional.ofNullable(kind(parent.kind).children).orElse(List.of()).contains(type), "不能在该记录下新增此类型");
                allowed(childWrite(type, parent, actor));
                row.parentId = parent.id;
            } else {
                allowed(actor.manager() || !definition.mode.equals("manager") && !type.equals("notice"));
            }
        } else {
            allowed(editable(row, actor));
            state(Objects.equals(row.version, input.version), "记录已变更，请刷新后重试");
        }

        if (!creating && type.equals("point")) {
            check(row.code.equalsIgnoreCase(str(fields.get("code")))
                    && Objects.equals(row.parentId, id(fields.get("parentId")))
                    && Objects.equals(row.fields.get("category"), fields.get("category")), "已建点位的编号、设备和类型不可更改");
        }
        for (var field : definition.fields) {
            Object source = fields.get(field.key);
            if (source == null || str(source).isEmpty()) {
                check(!field.required, "请填写" + field.label);
                row.fields.remove(field.key);
            } else {
                row.fields.put(field.key, validate(field, source, actor));
            }
        }
        row.code = Optional.ofNullable(row.fields.get("code")).map(Object::toString).map(s -> s.toUpperCase(Locale.ROOT)).orElse(null);
        row.customerId = id(row.fields.get("customerId"));
        row.productId = id(row.fields.get("productId"));
        if (!definition.mode.equals("child")) row.parentId = id(row.fields.get("parentId"));
        applyRules(row, actor);
        BusinessRecord saved = persist(row);
        if (type.equals("reading")) updatePoint(saved);
        if (type.equals("execution") && "SHIP".equals(saved.fields.get("phase"))
                && amount(saved.fields.get("progress")).intValue() == 100) scheduleDelivery(get(saved.parentId), date(saved.fields.get("date")));
        return saved;
    }

    private Object validate(Field field, Object raw, Actor actor) {
        String text = str(raw);
        check(text.length() <= 10000, field.label + "内容过长");
        return switch (field.type) {
            case "text", "textarea" -> {
                check(raw instanceof String && text.length() <= (field.key.equals("code") ? 100 : field.type.equals("textarea") ? 4000 : 250), field.label + "格式无效或内容过长");
                yield text;
            }
            case "date" -> date(raw).toString();
            case "datetime-local" -> timestamp(raw).toString();
            case "money", "decimal", "integer" -> {
                var number = amount(raw);
                int scale = field.type.equals("integer") ? 0 : field.type.equals("money") ? 2 : 6;
                check(number.abs().compareTo(new BigDecimal("9999999999.99")) <= 0
                        && number.stripTrailingZeros().scale() <= scale
                        && (!oneOf(field.type, "money", "integer") || number.signum() >= 0)
                        && (!field.type.equals("integer") || number.compareTo(new BigDecimal("1000000")) <= 0),
                        field.label + "超出范围或精度无效");
                yield number.toPlainString();
            }
            case "select" -> {
                check(field.options.containsKey(text), field.label + "选项无效");
                yield text;
            }
            case "customers", "products" -> {
                Long number = id(raw);
                if (field.type.equals("customers")) Crud.require(customers, number);
                else Crud.require(products, number);
                yield number;
            }
            case "point[]" -> {
                var numbers = ids(raw);
                check(!numbers.isEmpty(), "至少选择一个点位");
                for (long number : numbers) allowed(visible(ref("point", number), actor));
                yield numbers;
            }
            default -> {
                var linked = ref(field.type, raw);
                allowed(visible(linked, actor));
                yield linked.id;
            }
        };
    }

    private void applyRules(BusinessRecord row, Actor actor) {
        var f = row.fields;
        BusinessRecord parent = row.parentId == null ? null : get(row.parentId);
        if (parent != null && Set.of("service","equipment").contains(row.kind)) {
            check(parent.state.equals("ACTIVE"), "主合同须完成审批");
            row.customerId = parent.customerId;
        }
        if (row.kind.equals("space") && parent != null) {
            for (var next = parent; next != null; next = next.parentId == null ? null : get(next.parentId)) {
                check(!Objects.equals(next.id, row.id) && Objects.equals(next.customerId, row.customerId), "上级空间须属于同一客户，且不能循环");
            }
        }
        switch (row.kind) {
            case "opportunity" -> {
                check(row.customerId != null || f.containsKey("temporary"), "请填写准确客户或临时客户名称");
                f.putIfAbsent("origin", actor.region());
            }
            case "quoteLine" -> {
                check(amount(f.get("qty")).signum() > 0, "数量须大于 0");
                if ("PRODUCT".equals(f.get("category"))) {
                    check(row.productId != null, "请选择目录产品");
                    var department = Crud.require(regions, Crud.require(employees, parent.ownerId).regionId).department;
                    var entry = prices.findByDepartmentOrderByIdDesc(department).stream().filter(p -> p.productId.equals(row.productId)).findFirst();
                    f.put("price", entry.orElseThrow(() -> bad("该产品没有报价人所属部门的报价")).unitPrice.toPlainString());
                    f.put("name", Crud.require(products, row.productId).name);
                } else {
                    check(f.containsKey("name") && f.containsKey("price"), "请填写服务名称和服务单价");
                    row.productId = null;
                    f.remove("productId");
                }
            }
            case "contractLine" -> {
                check(amount(f.get("qty")).signum() > 0, "数量须大于 0");
                if (f.containsKey("inventoryId")) {
                    var stock = ref("inventory", f.get("inventoryId"));
                    state(stock.state.equals("ACTIVE") && Objects.equals(id(stock.fields.get("reservedBy")), parent.ownerId)
                            && row.productId.equals(stock.productId), "只可选择合同经办人已预留且型号相符的库存");
                    check(amount(f.get("qty")).compareTo(amount(stock.fields.get("qty"))) == 0, "合同降库数量须等于该库存批次数量");
                }
            }
            case "contract" -> {
                check(amount(f.get("amount")).signum() > 0, "合同金额须大于 0");
                if (f.containsKey("opportunityId")) {
                    var opportunity = ref("opportunity", f.get("opportunityId"));
                    check(opportunity.customerId == null || opportunity.customerId.equals(row.customerId), "合同客户与商机客户不一致");
                }
            }
            case "execution" -> check(amount(f.get("progress")).intValue() <= 100, "进度须介于 0 至 100");
            case "receipt", "plan" -> {
                if (row.kind.equals("receipt")) check(!date(f.get("date")).isAfter(today()), "到账日期不能晚于今天");
                check(amount(f.get("amount")).signum() > 0, "金额须大于 0");
                var total = children(parent, row.kind).stream().filter(item -> !Objects.equals(item.id, row.id))
                        .map(item -> amount(item.fields.get("amount"))).reduce(amount(f.get("amount")), BigDecimal::add);
                if (row.kind.equals("plan") && parent.state.equals("ACTIVE")) {
                    state(total.compareTo(amount(parent.fields.get("amount"))) == 0, "生效合同的计划总额必须保持等于合同金额");
                } else check(total.compareTo(amount(parent.fields.get("amount"))) <= 0, "累计金额不可超过合同金额");
            }
            case "equipment" -> check(children(parent, "contractLine").stream().anyMatch(line -> line.productId.equals(row.productId)), "设备型号须属于合同明细");
            case "maintenance" -> {
                if (f.containsKey("equipmentId")) {
                    var eq = ref("equipment", f.get("equipmentId"));
                    check(row.productId.equals(eq.productId), "设备与型号不一致");
                }
                var duplicate = records.findByKindOrderByIdDesc("maintenance").stream().anyMatch(item ->
                        !Objects.equals(item.id, row.id) && item.productId.equals(row.productId)
                        && Objects.equals(id(item.fields.get("equipmentId")), id(f.get("equipmentId"))));
                check(!duplicate, "该型号或设备已有维护计划");
            }
            case "point" -> validatePoint(row);
            case "reading" -> {
                check("REAL".equals(parent.fields.get("category")), "虚点由公式计算");
                var time = timestamp(f.get("timestamp"));
                check(children(parent, "reading").stream().noneMatch(r -> timestamp(r.fields.get("timestamp")).equals(time)),
                        "同一点位和时刻已存在采集值");
            }
            case "analysisModel" -> {
                for (var point : linked(row, "pointIds")) check(ref("point", point).parentId.equals(parent.id), "分析点位须属于同一设备");
            }
            default -> {}
        }
    }

    private BusinessRecord persist(BusinessRecord row) {
        // Jackson reads untyped JSON integers as Integer when they fit. Keep the
        // same types in memory so Hibernate's JSON snapshot remains equal after flush.
        row.fields.replaceAll((key, value) -> jsonValue(value));
        return records.saveAndFlush(row);
    }

    private static Object jsonValue(Object value) {
        if (value instanceof Long number && number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE) return number.intValue();
        if (value instanceof List<?> items) return items.stream().map(BusinessDesk::jsonValue).toList();
        if (value instanceof Map<?, ?> fields) {
            Map<String, Object> normalized = new LinkedHashMap<>();
            fields.forEach((key, item) -> normalized.put(key.toString(), jsonValue(item)));
            return normalized;
        }
        return value;
    }

    List<BusinessRecord> children(BusinessRecord parent, String kind) {
        return records.findByParentIdOrderByIdAsc(parent.id).stream().filter(row -> row.kind.equals(kind)).toList();
    }

    void delete(BusinessRecord row, long version, Actor actor) {
        allowed(editable(row, actor));
        state(Objects.equals(row.version, version), "记录已变更，请刷新后重试");
        state(records.findByParentIdOrderByIdAsc(row.id).isEmpty() && files.findByRecordIdOrderById(row.id).isEmpty(), "请先清理关联明细与附件");
        if (row.kind.equals("plan")) state(!get(row.parentId).state.equals("ACTIVE"), "生效合同的应收计划不能删除");
        for (var other : records.findAll()) {
            if (row.id.equals(other.id)) continue;
            for (var field : kind(other.kind).fields) {
                var value = other.fields.get(field.key);
                boolean matches = value != null && (field.type.equals(row.kind) && Objects.equals(id(value), row.id)
                        || row.kind.equals("point") && field.type.equals("point[]") && ids(value).contains(row.id));
                state(!matches, "该记录已被其他业务引用");
            }
            if (row.kind.equals("point") && other.kind.equals("point") && other.fields.containsKey("formula")) {
                state(!formula(other).containsKey(row.code), "该点位被虚点公式引用");
            }
        }
        Crud.remove(records, row);
    }

    BusinessRecord perform(BusinessRecord row, String action, Action input, Actor actor) {
        allowed(visible(row, actor));
        state(Objects.equals(row.version, input.version), "状态已变化，请刷新后重试");
        allowed(actions(row, actor).contains(action));
        var f = row.fields;
        var p = input.fields == null ? Map.<String, Object>of() : input.fields;
        switch (action) {
            case "submit" -> {
                if (row.kind.equals("opportunity")) row.state = "SUBMITTED";
                else {
                    var reviewers = ids(p.get("approvers"));
                    check(!reviewers.isEmpty() && reviewers.size() <= 8, "请选择 1 至 8 个审批节点");
                    reviewers.forEach(person -> account(person, "审批人"));
                    if (row.kind.equals("bid")) {
                        state(!files.findByRecordIdOrderById(row.id).isEmpty(), "请先上传投标文件");
                    } else {
                        validateContract(row, false);
                    }
                    f.put("approvers", reviewers);
                    f.put("step", 0);
                    f.remove("approvalLog");
                    row.state = "PENDING";
                }
            }
            case "share" -> {
                var selected = ids(p.get("regions"));
                check(!selected.isEmpty(), "请选择要传递的片区");
                selected.forEach(region -> Crud.require(regions, region));
                var combined = new LinkedHashSet<>(linked(row, "regions"));
                combined.addAll(selected);
                f.put("regions", List.copyOf(combined));
            }
            case "assign" -> {
                var selected = ids(p.get("assignees"));
                check(!selected.isEmpty(), "请选择跟踪员工");
                var covered = new HashSet<>(linked(row, "regions"));
                covered.add(id(f.get("origin")));
                for (var person : selected) {
                    var assigned = account(person, "跟踪员工");
                    check(covered.contains(assigned.regionId), "请先将机会传递到该员工所属片区");
                }
                var combined = new LinkedHashSet<>(linked(row, "assignees"));
                combined.addAll(selected);
                f.put("assignees", List.copyOf(combined));
                row.state = "TRACKING";
            }
            case "close", "end" -> {
                f.put("closedReason", text(p, "reason", 500));
                row.state = "CLOSED";
            }
            case "reserve" -> f.put("reservedBy", actor.id());
            case "release" -> {
                boolean used = records.findByKindOrderByIdDesc("contractLine").stream()
                        .anyMatch(line -> Objects.equals(id(line.fields.get("inventoryId")), row.id));
                state(!used, "该库存已列入合同明细，请先解除关联");
                f.remove("reservedBy");
            }
            case "issue" -> {
                var lines = children(row, "quoteLine");
                state(!lines.isEmpty(), "请先添加报价明细");
                f.put("total", lineTotal(lines).toPlainString());
                row.state = "ISSUED";
            }
            case "approve", "reject" -> {
                int step = Integer.parseInt(str(f.get("step")));
                var history = new ArrayList<>();
                if (f.get("approvalLog") instanceof List<?> previous) history.addAll(previous);
                String note = str(p.get("reason"));
                check(note.length() <= 500 && (!action.equals("reject") || !note.isEmpty()), "驳回须说明原因（最多 500 字）");
                history.add(Map.of("employeeId", actor.id(), "date", today().toString(), "result", action, "note", note));
                f.put("approvalLog", history);
                if (action.equals("reject")) row.state = "REJECTED";
                else if (step + 1 < linked(row, "approvers").size()) f.put("step", step + 1);
                else if (row.kind.equals("bid")) row.state = "APPROVED";
                else {
                    validateContract(row, true);
                    row.state = "ACTIVE";
                    if (f.containsKey("opportunityId")) closeOpportunity(ref("opportunity", f.get("opportunityId")), "合同 " + row.code + " 已生效");
                }
            }
            case "bidResult" -> {
                String result = str(p.get("result"));
                check(oneOf(result, "WON", "LOST", "VOID", "NO_BID"), "请选择投标结果");
                f.put("result", result);
                f.put("summary", text(p, "summary", 2000));
                row.state = "ARCHIVED";
                if (oneOf(result, "LOST", "VOID") && f.containsKey("opportunityId")) {
                    closeOpportunity(ref("opportunity", f.get("opportunityId")), result.equals("LOST") ? "未中标" : "废标");
                }
            }
            case "dispatch" -> {
                f.put("handler", account(id(p.get("handler")), "处理人员").id);
                row.state = "WARRANTY".equals(f.get("category")) ? "WARRANTY" : "IN_PROGRESS";
            }
            case "warrantyFree", "warrantyPaid" -> {
                f.put("fee", action.equals("warrantyFree") ? "FREE" : "PAID");
                row.state = "IN_PROGRESS";
            }
            case "complete" -> {
                var serial = text(p, "serial", 100);
                var contract = get(row.parentId);
                boolean found = children(contract, "contractLine").stream().anyMatch(line -> serial.equals(line.fields.get("serial")))
                        || children(contract, "equipment").stream().anyMatch(eq -> serial.equalsIgnoreCase(eq.code));
                check(found, "请选择该主合同所属设备编号");
                f.put("serial", serial);
                f.put("resolution", text(p, "resolution", 2000));
                row.state = "COMPLETED";
            }
            case "callback" -> {
                f.put("reviewer", account(id(p.get("reviewer")), "回访人员").id);
                row.state = "CALLBACK";
            }
            case "review" -> {
                Long score = id(p.get("score"));
                check(score != null && score >= 1 && score <= 5, "评分范围为 1 至 5");
                f.put("score", score);
                f.put("evaluation", text(p, "evaluation", 2000));
                row.state = "CLOSED";
            }
            case "publish" -> row.state = "PUBLISHED";
            case "withdraw" -> row.state = "DRAFT";
            case "maintained" -> {
                f.put("result", text(p, "result", 2000));
                f.put("completed", today().toString());
                row.state = "DONE";
            }
            default -> throw bad("操作不存在");
        }
        return persist(row);
    }

    private Employee account(Long person, String label) {
        check(person != null, "请选择" + label);
        var employee = Crud.require(employees, person);
        check(SecurityConfig.ACCOUNT_EMPLOYEE.containsValue(employee.code), "请选择有系统登录账号的" + label);
        return employee;
    }

    private void closeOpportunity(BusinessRecord row, String reason) {
        row.state = "CLOSED";
        row.fields.put("closedReason", reason);
        persist(row);
    }
    private BigDecimal lineTotal(List<BusinessRecord> lines) {
        return lines.stream().map(line -> amount(line.fields.get("qty")).multiply(amount(line.fields.get("price"))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    private void validateContract(BusinessRecord contract, boolean finalize) {
        var lines = children(contract, "contractLine");
        var total = amount(contract.fields.get("amount"));
        state(!lines.isEmpty() && lineTotal(lines).compareTo(total) == 0, "请添加合同明细，其合计须等于合同总额");
        state(children(contract, "plan").stream().map(row -> amount(row.fields.get("amount")))
                .reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(total) == 0, "应收计划合计须等于合同总额");
        if (contract.fields.containsKey("bidId")) {
            var bid = ref("bid", contract.fields.get("bidId"));
            state(bid.state.equals("ARCHIVED") && "WON".equals(bid.fields.get("result")), "仅可关联合同对应的中标投标");
            state(Objects.equals(id(contract.fields.get("opportunityId")), id(bid.fields.get("opportunityId"))), "投标与合同机会应一致");
        }
        if (contract.fields.containsKey("quoteId")) {
            var quote = ref("quote", contract.fields.get("quoteId"));
            state(quote.state.equals("ISSUED") && Objects.equals(id(quote.fields.get("opportunityId")), id(contract.fields.get("opportunityId"))),
                    "请选择属于同一机会的已生成报价");
        }
        if (contract.fields.containsKey("opportunityId")) {
            var opp = ref("opportunity", contract.fields.get("opportunityId"));
            state(!oneOf(opp.state, "DRAFT", "CLOSED"), "销售机会须已经提交且尚未关闭");
            state(opp.customerId == null || opp.customerId.equals(contract.customerId), "销售机会与合同客户不一致");
            if (finalize && opp.customerId == null) {
                opp.customerId = contract.customerId;
                opp.fields.put("customerId", contract.customerId);
                persist(opp);
            }
        }
        var used = new HashSet<Long>();
        for (var line : lines) {
            var stockId = id(line.fields.get("inventoryId"));
            if (stockId == null) continue;
            var stock = ref("inventory", stockId);
            state(used.add(stockId) && stock.state.equals("ACTIVE") &&
                    Objects.equals(id(stock.fields.get("reservedBy")), contract.ownerId), "该降库库存重复或已不可用");
            if (finalize) {
                stock.state = "USED";
                stock.fields.put("contractId", contract.id);
                persist(stock);
            }
        }
    }
    private void scheduleDelivery(BusinessRecord contract, LocalDate delivery) {
        var policies = records.findByKindOrderByIdDesc("maintenance");
        for (var eq : children(contract, "equipment")) {
            var policy = policies.stream().filter(row -> row.state.equals("ACTIVE") && row.productId.equals(eq.productId)
                    && row.fields.get("equipmentId") == null && row.fields.get("interval") != null).findFirst();
            if (policy.isEmpty() || policies.stream().anyMatch(row -> Objects.equals(id(row.fields.get("equipmentId")), eq.id))) continue;
            var task = new BusinessRecord();
            task.kind = "maintenance";
            task.state = "ACTIVE";
            task.ownerId = contract.ownerId;
            task.createdOn = today();
            task.productId = eq.productId;
            task.fields.putAll(policy.get().fields);
            task.fields.put("equipmentId", eq.id);
            task.fields.put("due", delivery.plusDays(amount(policy.get().fields.get("interval")).longValueExact()).toString());
            persist(task);
        }
    }

    record Stage(long id, String name, String due, BigDecimal planned, BigDecimal received, BigDecimal outstanding, boolean dueNow) {}
    record Account(long contractId, String code, String name, String customer, long regionId, String department,
                   BigDecimal total, BigDecimal due, BigDecimal received, BigDecimal dueReceived, BigDecimal variance, List<Stage> stages) {}

    Account accountSummary(BusinessRecord contract) {
        var customer = Crud.require(customers, contract.customerId);
        var region = Crud.require(regions, customer.regionId);
        var plans = children(contract, "plan").stream().sorted(Comparator
                .comparing((BusinessRecord p) -> date(p.fields.get("due"))).thenComparing(p -> p.id)).toList();
        var paid = children(contract, "receipt").stream().map(r -> amount(r.fields.get("amount"))).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = paid;
        BigDecimal due = BigDecimal.ZERO;
        BigDecimal dueReceived = BigDecimal.ZERO;
        List<Stage> stages = new ArrayList<>();
        for (var plan : plans) {
            var p = plan.fields;
            BigDecimal planned = amount(p.get("amount"));
            BigDecimal allocated = available.min(planned);
            available = available.subtract(allocated);
            var dueNow = !date(p.get("due")).isAfter(today());
            if (dueNow) {
                due = due.add(planned);
                dueReceived = dueReceived.add(allocated);
            }
            stages.add(new Stage(plan.id, str(p.get("name")), str(p.get("due")), planned, allocated, planned.subtract(allocated), dueNow));
        }
        return new Account(contract.id, contract.code, str(contract.fields.get("name")), customer.name, region.id,
                region.department.name(), amount(contract.fields.get("amount")), due, paid, dueReceived, due.subtract(dueReceived), stages);
    }

    private Map<String, BigDecimal> formula(BusinessRecord point) {
        var parts = str(point.fields.get("formula")).split(",", -1);
        check(parts.length <= 20, "公式最多可引用 20 个点位");
        var terms = new LinkedHashMap<String, BigDecimal>();
        for (String part : parts) {
            var pair = part.trim().toUpperCase(Locale.ROOT).split(":", -1);
            check(pair.length == 2 && !pair[0].isBlank(), "公式格式为 点位编号:权重,点位编号:权重");
            var weight = amount(pair[1]);
            check(weight.abs().compareTo(BigDecimal.valueOf(10000)) <= 0 && weight.scale() <= 6 && !terms.containsKey(pair[0]), "公式权重或编号无效");
            terms.put(pair[0], weight);
        }
        return terms;
    }
    private void validatePoint(BusinessRecord point) {
        var f = point.fields;
        if (f.containsKey("factor")) check(amount(f.get("factor")).signum() > 0, "倍率须大于零");
        if (f.containsKey("low") && f.containsKey("high")) check(amount(f.get("low")).compareTo(amount(f.get("high"))) < 0, "上限须大于下限");
        var space = ref("space", f.get("spaceId"));
        check(Objects.equals(space.customerId, get(point.parentId).customerId), "设备与安装空间须属于同一客户");
        if ("VIRTUAL".equals(f.get("category"))) {
            for (var code : formula(point).keySet()) sourcePoint(point, code);
            if (point.id != null) check(children(point, "reading").isEmpty(), "已有实测历史的点位不可切换为虚点");
        }
    }
    private BusinessRecord sourcePoint(BusinessRecord point, String code) {
        return children(get(point.parentId), "point").stream().filter(row -> "REAL".equals(row.fields.get("category")) && code.equals(row.code)
                && !Objects.equals(row.id, point.id)).findFirst().orElseThrow(() -> bad("公式仅可引用同一设备的实点：" + code));
    }
    private void updatePoint(BusinessRecord sample) {
        var point = get(sample.parentId);
        var current = point.fields.get("latestAt");
        if (current == null || !timestamp(sample.fields.get("timestamp")).isBefore(timestamp(current))) {
            point.fields.put("latest", measured(point, sample).toPlainString());
            point.fields.put("latestAt", sample.fields.get("timestamp"));
            persist(point);
        }
    }
    private BigDecimal measured(BusinessRecord point, BusinessRecord sample) {
        return amount(sample.fields.get("value")).multiply(amount(point.fields.getOrDefault("factor", "1")));
    }
    boolean alarm(BusinessRecord point, BigDecimal value) {
        var f = point.fields;
        return f.containsKey("low") && value.compareTo(amount(f.get("low"))) < 0
                || f.containsKey("high") && value.compareTo(amount(f.get("high"))) > 0;
    }
    Map<LocalDateTime, BigDecimal> readings(BusinessRecord point) {
        Map<LocalDateTime, BigDecimal> result = new TreeMap<>();
        if ("REAL".equals(point.fields.get("category"))) {
            for (var row : children(point, "reading")) result.put(timestamp(row.fields.get("timestamp")), measured(point, row));
        } else {
            boolean first = true;
            for (var term : formula(point).entrySet()) {
                var values = readings(sourcePoint(point, term.getKey()));
                if (first) {
                    values.forEach((date, value) -> result.put(date, value.multiply(term.getValue())));
                    first = false;
                } else {
                    result.keySet().retainAll(values.keySet());
                    result.replaceAll((date, value) -> value.add(values.get(date).multiply(term.getValue())));
                }
            }
        }
        return result;
    }
    record Sample(String time, BigDecimal value, boolean alarm) {}
    record Bucket(String time, BigDecimal average, BigDecimal low, BigDecimal high, int count) {}
    record Series(long id, String name, String unit, List<Sample> samples, List<Bucket> buckets, Sample latest) {}
    Series series(BusinessRecord point, String grain, LocalDate from, LocalDate to) {
        Map<LocalDateTime, BigDecimal> readings = readings(point);
        List<Sample> samples = new ArrayList<>();
        Map<LocalDateTime, List<BigDecimal>> grouped = new TreeMap<>();
        readings.forEach((time, value) -> {
            if (time.toLocalDate().isBefore(from) || time.toLocalDate().isAfter(to)) return;
            samples.add(new Sample(time.toString(), value, alarm(point, value)));
            var bucket = switch (grain) {
                case "hour" -> time.withMinute(0).withSecond(0).withNano(0);
                case "week" -> time.toLocalDate().with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
                case "month" -> time.toLocalDate().withDayOfMonth(1).atStartOfDay();
                default -> time.toLocalDate().atStartOfDay();
            };
            grouped.computeIfAbsent(bucket, key -> new ArrayList<>()).add(value);
        });
        var buckets = grouped.entrySet().stream().map(entry -> {
            var data = entry.getValue();
            var avg = data.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal.valueOf(data.size()), 4, RoundingMode.HALF_UP).stripTrailingZeros();
            return new Bucket(entry.getKey().toString(), avg, Collections.min(data), Collections.max(data), data.size());
        }).toList();
        var latest = readings.isEmpty() ? null : Collections.max(readings.keySet());
        return new Series(point.id, str(point.fields.get("name")), str(point.fields.get("unit")), samples, buckets,
                latest == null ? null : new Sample(latest.toString(), readings.get(latest), alarm(point, readings.get(latest))));
    }
}
