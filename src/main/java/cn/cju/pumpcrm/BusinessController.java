package cn.cju.pumpcrm;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

import static cn.cju.pumpcrm.BusinessDesk.*;

@RestController
@RequestMapping("/api/business")
class BusinessController {
    private static final long MAX_FILE = 8L * 1024 * 1024;
    private final BusinessDesk desk;

    BusinessController(BusinessDesk desk) { this.desk = desk; }

    record Detail(View row, Map<String, List<View>> children, List<String> childWrites,
                  List<BusinessFileRepository.Info> files, boolean canUpload, List<View> related, Account account) {}
    record Lookup(long id, String label, Map<String, Object> fields) {}

    @GetMapping("/schema")
    Map<String, Kind> schema() { return desk.schema; }

    @GetMapping("/list/{kind}")
    @Transactional(readOnly = true)
    List<View> list(@PathVariable String kind, Authentication auth) {
        desk.kind(kind);
        var actor = desk.actor(auth);
        return desk.records.findByKindOrderByIdDesc(kind).stream().filter(r -> desk.visible(r, actor))
                .map(row -> desk.view(row, actor)).toList();
    }

    @GetMapping("/options")
    @Transactional(readOnly = true)
    Map<String, List<Lookup>> options(Authentication auth) {
        var actor = desk.actor(auth);
        var result = new LinkedHashMap<String, List<Lookup>>();
        desk.schema.forEach((key, kind) -> {
            if (!kind.mode().equals("child") || key.equals("contractLine")) {
                result.put(key, desk.records.findByKindOrderByIdDesc(key).stream().filter(r -> desk.visible(r, actor))
                        .map(r -> new Lookup(r.id, title(r), optionFields(r))).toList());
            }
        });
        return result;
    }
    private Map<String, Object> optionFields(BusinessRecord row) {
        var info = new LinkedHashMap<String, Object>();
        if (row.parentId != null) info.put("parentId", row.parentId);
        if (row.kind.equals("contractLine") && row.fields.containsKey("serial")) info.put("serial", row.fields.get("serial"));
        if (row.kind.equals("equipment")) info.put("serial", row.code);
        info.put("state", row.state);
        return info;
    }

    private String title(BusinessRecord row) {
        String name = str(row.fields.getOrDefault("name", row.fields.get("serial")));
        if (name.isEmpty() && row.productId != null) name = Crud.require(desk.products, row.productId).model;
        return row.code == null || row.code.equals(name) ? name : (row.code + (name.isEmpty() ? "" : " · " + name));
    }

    @GetMapping("/record/{id}")
    @Transactional(readOnly = true)
    Detail detail(@PathVariable long id, Authentication auth) {
        var actor = desk.actor(auth);
        var row = desk.get(id);
        allowed(desk.visible(row, actor));
        var types = Optional.ofNullable(desk.kind(row.kind).children()).orElse(List.of());
        var children = new LinkedHashMap<String, List<View>>();
        for (var type : types) {
            if (finance(type) && !financeAllowed(row, actor)) continue;
            children.put(type, desk.children(row, type).stream().filter(r -> desk.visible(r, actor)).map(r -> desk.view(r, actor)).toList());
        }
        List<View> related = desk.records.findByParentIdOrderByIdAsc(row.id).stream()
                .filter(r -> !desk.kind(r.kind).mode().equals("child") && desk.visible(r, actor)).map(r -> desk.view(r, actor)).toList();
        return new Detail(desk.view(row, actor), children, types.stream().filter(s -> desk.childWrite(s, row, actor)).toList(),
                desk.files.findByRecordIdOrderById(row.id), canUpload(row, actor), related,
                row.kind.equals("contract") && row.state.equals("ACTIVE") && financeAllowed(row, actor) ? desk.accountSummary(row) : null);
    }
    private boolean finance(String kind) { return oneOf(kind, "plan", "receipt"); }
    private boolean financeAllowed(BusinessRecord contract, Actor actor) {
        return actor.manager() || contract.ownerId == actor.id() || linked(contract, "approvers").contains(actor.id());
    }

    @GetMapping("/customer/{id}")
    @Transactional(readOnly = true)
    List<View> customer(@PathVariable long id, Authentication auth) {
        var actor = desk.actor(auth);
        Crud.require(desk.customers, id);
        return desk.records.findByCustomerIdOrderByIdDesc(id).stream()
                .filter(row -> oneOf(row.kind, "contract", "service", "opportunity", "visit") && desk.visible(row, actor))
                .map(row -> desk.view(row, actor)).toList();
    }

    record Reminder(String title, String page, long count) {}

    @GetMapping("/reminders")
    @Transactional(readOnly = true)
    List<Reminder> reminders(Authentication auth) {
        var actor = desk.actor(auth);
        long due = receivables(auth).stream().filter(a -> a.variance().signum() > 0).count();
        long maintenance = desk.records.findByKindOrderByIdDesc("maintenance").stream()
                .filter(r -> r.state.equals("ACTIVE") && !date(r.fields.get("due")).isAfter(today())).count();
        long service = desk.records.findByKindOrderByIdDesc("service").stream().filter(r -> desk.visible(r, actor))
                .filter(r -> desk.actions(r, actor).stream().anyMatch(a -> oneOf(a, "dispatch", "warrantyFree", "complete", "callback", "review"))).count();
        return List.of(new Reminder("应收账到期未结", "receivables", due), new Reminder("主动维护到期", "service/maintenance", maintenance),
                new Reminder("售后任务待办", "service/service", service));
    }

    @GetMapping("/receivables")
    @Transactional(readOnly = true)
    List<Account> receivables(Authentication auth) {
        var actor = desk.actor(auth);
        return desk.records.findByKindOrderByIdDesc("contract").stream()
                .filter(row -> row.state.equals("ACTIVE") && financeAllowed(row, actor)).map(desk::accountSummary).toList();
    }

    @PostMapping("/list/{kind}")
    @ResponseStatus(HttpStatus.CREATED)
    View create(@PathVariable String kind, @RequestParam(required = false) Long parentId, @RequestBody Edit input, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            return desk.view(desk.save(kind, null, parentId, input, actor), actor);
        });
    }

    @PutMapping("/record/{id}")
    View edit(@PathVariable long id, @RequestBody Edit input, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            var row = desk.get(id);
            allowed(desk.visible(row, actor));
            return desk.view(desk.save(row.kind, row, null, input, actor), actor);
        });
    }

    @DeleteMapping("/record/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id, @RequestParam long version, Authentication auth) {
        desk.write(() -> {
            var actor = desk.actor(auth);
            var row = desk.get(id);
            allowed(desk.visible(row, actor));
            desk.delete(row, version, actor);
            return null;
        });
    }

    @PostMapping("/record/{id}/action/{name}")
    View action(@PathVariable long id, @PathVariable String name, @RequestBody Action action, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            return desk.view(desk.perform(desk.get(id), name, action, actor), actor);
        });
    }

    record QuoteProducts(List<Long> productIds) {}

    @PostMapping("/record/{id}/quote-products")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Integer> quoteProducts(@PathVariable long id, @RequestBody QuoteProducts body, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            var quote = desk.ref("quote", id);
            allowed(desk.childWrite("quoteLine", quote, actor));
            var selected = ids(body.productIds);
            check(!selected.isEmpty(), "请选择目录产品");
            for (var product : selected) {
                desk.save("quoteLine", null, quote.id, new Edit(null, Map.of("category", "PRODUCT", "productId", product, "qty", "1")), actor);
            }
            return Map.of("count", selected.size());
        });
    }

    private boolean canUpload(BusinessRecord row, Actor actor) {
        return desk.kind(row.kind).files() && (desk.editable(row, actor)
                || row.kind.equals("service") && Objects.equals(id(row.fields.get("handler")), actor.id())
                    && row.state.equals("IN_PROGRESS"));
    }

    @PostMapping("/record/{id}/files")
    @ResponseStatus(HttpStatus.CREATED)
    List<BusinessFileRepository.Info> upload(@PathVariable long id, @RequestParam List<MultipartFile> files, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            var row = desk.get(id);
            allowed(desk.visible(row, actor) && canUpload(row, actor));
            check(!files.isEmpty() && files.size() <= 10 && desk.files.findByRecordIdOrderById(id).size() + files.size() <= 25,
                    "每次最多上传 10 个文件，每条记录最多 25 个文件");
            for (var input : files) {
                check(!input.isEmpty() && input.getSize() <= MAX_FILE, "附件须非空且不超过 8 MB");
                var file = new BusinessFile();
                file.record = row;
                var path = str(input.getOriginalFilename()).replace('\\', '/');
                file.filename = path.substring(path.lastIndexOf('/') + 1).replaceAll("[\\p{Cntrl}]", "");
                check(!file.filename.isBlank() && file.filename.length() <= 200, "文件名无效");
                try { file.content = input.getBytes(); }
                catch (IOException ex) { throw bad("附件读取失败"); }
                desk.files.save(file);
            }
            return desk.files.findByRecordIdOrderById(id);
        });
    }

    @GetMapping("/file/{id}")
    @Transactional(readOnly = true)
    ResponseEntity<byte[]> download(@PathVariable long id, Authentication auth) {
        var file = Crud.require(desk.files, id);
        allowed(desk.visible(desk.get(file.record.getIdForBusiness()), desk.actor(auth)));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.filename, StandardCharsets.UTF_8).build().toString())
                .body(file.content);
    }

    @DeleteMapping("/file/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteFile(@PathVariable long id, Authentication auth) {
        desk.write(() -> {
            var file = Crud.require(desk.files, id);
            var row = desk.get(file.record.getIdForBusiness());
            var actor = desk.actor(auth);
            allowed(desk.visible(row, actor) && canUpload(row, actor));
            Crud.remove(desk.files, file);
            return null;
        });
    }

    @GetMapping("/series/{id}")
    @Transactional(readOnly = true)
    List<Series> series(@PathVariable long id, @RequestParam(defaultValue = "day") String grain,
                        @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to, Authentication auth) {
        var actor = desk.actor(auth);
        var row = desk.get(id);
        allowed(desk.visible(row, actor));
        var start = from == null ? today().minusDays(30) : from;
        var end = to == null ? today() : to;
        check(!end.isBefore(start) && !end.isAfter(start.plusYears(1)), "日期范围须不超过一年");
        check(oneOf(grain, "hour", "day", "week", "month"), "聚合粒度无效");
        var ids = row.kind.equals("point") ? List.of(row.id) : linked(desk.ref("analysisModel", id), "pointIds");
        return ids.stream().map(point -> desk.series(desk.ref("point", point), grain, start, end)).toList();
    }

    record ImportRows(String csv) {}
    @PostMapping("/series/{id}/import")
    Map<String, Integer> importSamples(@PathVariable long id, @RequestBody ImportRows input, Authentication auth) {
        return desk.write(() -> {
            var actor = desk.actor(auth);
            allowed(actor.manager());
            var point = desk.ref("point", id);
            check(input.csv != null && input.csv.length() <= 50000, "请提供不超过 50000 字符的采样数据");
            int count = 0;
            for (String line : input.csv.split("\\R")) {
                if (line.isBlank() || line.trim().equalsIgnoreCase("timestamp,value")) continue;
                var columns = line.split(",", -1);
                check(columns.length == 2 && count < 500, "每行应为 时间,值，单次最多 500 条");
                desk.save("reading", null, point.id, new Edit(null, Map.of("timestamp", columns[0].trim(), "value", columns[1].trim())), actor);
                count++;
            }
            check(count > 0, "请提供至少一条采样数据");
            return Map.of("count", count);
        });
    }
}
