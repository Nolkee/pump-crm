package cn.cju.pumpcrm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static cn.cju.pumpcrm.Crud.*;
import static cn.cju.pumpcrm.CurrentUser.requireManager;

@RestController
@RequestMapping("/api")
class MasterDataController {
    private final RegionRepository regions;
    private final EmployeeRepository employees;
    private final CustomerRepository customers;
    private final ContactRepository contacts;
    private final ReferenceRepository references;
    private final ProductRepository products;
    private final AttachmentRepository attachments;

    MasterDataController(RegionRepository regions, EmployeeRepository employees, CustomerRepository customers,
                         ContactRepository contacts, ReferenceRepository references, ProductRepository products,
                         AttachmentRepository attachments) {
        this.regions = regions;
        this.employees = employees;
        this.customers = customers;
        this.contacts = contacts;
        this.references = references;
        this.products = products;
        this.attachments = attachments;
    }

    @GetMapping("/regions")
    List<Region> regions() {
        return list(regions, "id");
    }

    @PostMapping("/regions") @ResponseStatus(HttpStatus.CREATED)
    Region createRegion(@Valid @RequestBody Region input, Authentication auth) {
        requireManager(auth);
        normalize(input);
        return create(regions, input);
    }

    @PutMapping("/regions/{id}")
    Region editRegion(@PathVariable long id, @Valid @RequestBody Region input, Authentication auth) {
        requireManager(auth);
        normalize(input);
        return update(regions, require(regions, id), input);
    }

    @DeleteMapping("/regions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteRegion(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        remove(regions, require(regions, id));
    }

    @GetMapping("/employees")
    List<StaffSummary> employees(Authentication auth) {
        boolean manager = auth.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_MANAGER"));
        return list(employees, "id").stream().map(e -> StaffSummary.from(e, manager)).toList();
    }

    record StaffSummary(Long id, Long version, String code, String name, DomainTypes.Gender gender,
                        java.time.LocalDate birthday, String phone, String position, Long regionId) {
        static StaffSummary from(Employee e, boolean manager) {
            return new StaffSummary(e.id, e.version, e.code, e.name, e.gender,
                    manager ? e.birthday : null, manager ? e.phone : null, e.position, e.regionId);
        }
    }

    @PostMapping("/employees") @ResponseStatus(HttpStatus.CREATED)
    Employee createEmployee(@Valid @RequestBody Employee input, Authentication auth) {
        requireManager(auth);
        require(regions, input.regionId);
        normalize(input);
        return create(employees, input);
    }

    @PutMapping("/employees/{id}")
    Employee editEmployee(@PathVariable long id, @Valid @RequestBody Employee input, Authentication auth) {
        requireManager(auth);
        var previous = require(employees, id);
        require(regions, input.regionId);
        normalize(input);
        if (SecurityConfig.ACCOUNT_EMPLOYEE.containsValue(previous.code) && !previous.code.equals(input.code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "登录账户关联的人员编号需要保留");
        }
        return update(employees, previous, input);
    }

    @DeleteMapping("/employees/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteEmployee(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        var previous = require(employees, id);
        if (SecurityConfig.ACCOUNT_EMPLOYEE.containsValue(previous.code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "此人员已关联登录账户");
        }
        remove(employees, previous);
    }

    record Transfer(@NotEmpty @Size(max = 100) List<@NotNull Long> employeeIds, @NotNull Long regionId) {}

    @PostMapping("/employees/transfer") @Transactional
    List<Employee> transfer(@Valid @RequestBody Transfer input, Authentication auth) {
        requireManager(auth);
        require(regions, input.regionId());
        var people = input.employeeIds().stream().distinct().map(id -> require(employees, id)).toList();
        people.forEach(e -> e.regionId = input.regionId());
        employees.flush();
        return people;
    }

    @GetMapping("/customers")
    List<Customer> customers() {
        return list(customers, "id");
    }

    @PostMapping("/customers") @ResponseStatus(HttpStatus.CREATED)
    Customer createCustomer(@Valid @RequestBody Customer input, Authentication auth) {
        requireManager(auth);
        validateCustomer(input, 0L);
        return create(customers, input);
    }

    @PutMapping("/customers/{id}")
    Customer editCustomer(@PathVariable long id, @Valid @RequestBody Customer input, Authentication auth) {
        requireManager(auth);
        validateCustomer(input, id);
        return update(customers, require(customers, id), input);
    }

    @DeleteMapping("/customers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCustomer(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        remove(customers, require(customers, id));
    }

    @GetMapping("/customers/{id}/details")
    CustomerDetails customerDetails(@PathVariable long id) {
        return new CustomerDetails(require(customers, id), contacts.findByCustomerIdOrderByIdDesc(id),
                references.findByCustomerIdOrderByRecordDateDesc(id));
    }

    record CustomerDetails(Customer customer, List<Contact> contacts, List<CustomerReference> references) {}

    @PostMapping("/contacts") @ResponseStatus(HttpStatus.CREATED)
    Contact createContact(@Valid @RequestBody Contact input, Authentication auth) {
        requireManager(auth);
        require(customers, input.customerId);
        input.name = input.name.strip();
        return create(contacts, input);
    }

    @PutMapping("/contacts/{id}")
    Contact editContact(@PathVariable long id, @Valid @RequestBody Contact input, Authentication auth) {
        requireManager(auth);
        require(customers, input.customerId);
        input.name = input.name.strip();
        return update(contacts, require(contacts, id), input);
    }

    @DeleteMapping("/contacts/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteContact(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        remove(contacts, require(contacts, id));
    }

    @PostMapping("/references") @ResponseStatus(HttpStatus.CREATED)
    CustomerReference createReference(@Valid @RequestBody CustomerReference input, Authentication auth) {
        requireManager(auth);
        require(customers, input.customerId);
        return create(references, input);
    }

    @PutMapping("/references/{id}")
    CustomerReference editReference(@PathVariable long id, @Valid @RequestBody CustomerReference input, Authentication auth) {
        requireManager(auth);
        require(customers, input.customerId);
        return update(references, require(references, id), input);
    }

    @DeleteMapping("/references/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteReference(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        remove(references, require(references, id));
    }

    @GetMapping("/products")
    List<Product> products() {
        return list(products, "id");
    }

    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    Product createProduct(@Valid @RequestBody Product input, Authentication auth) {
        requireManager(auth);
        normalize(input);
        return create(products, input);
    }

    @PutMapping("/products/{id}")
    Product editProduct(@PathVariable long id, @Valid @RequestBody Product input, Authentication auth) {
        requireManager(auth);
        normalize(input);
        return update(products, require(products, id), input);
    }

    @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteProduct(@PathVariable long id, Authentication auth) {
        requireManager(auth);
        remove(products, require(products, id));
    }

    @GetMapping("/products/{id}/attachments")
    List<AttachmentRepository.Metadata> productAttachments(@PathVariable long id) {
        require(products, id);
        return attachments.findByProductIdOrderByIdAsc(id);
    }

    @PostMapping("/products/{id}/attachments") @Transactional(rollbackFor = IOException.class) @ResponseStatus(HttpStatus.CREATED)
    List<AttachmentRepository.Metadata> upload(@PathVariable long id, @RequestParam MultipartFile[] files,
                                               Authentication auth) throws IOException {
        requireManager(auth);
        require(products, id);
        if (files.length == 0 || files.length > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "每次请选择 1 到 10 个附件");
        }
        for (MultipartFile file : files) {
            String name = file.getOriginalFilename();
            if (file.isEmpty() || name == null || name.isBlank() || name.length() > 220
                    || name.matches("(?s).*[\\\\/\\p{Cntrl}].*") || name.equals(".") || name.equals("..")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "附件为空或文件名无效");
            }
            var attachment = new ProductAttachment();
            attachment.productId = id;
            attachment.filename = name;
            attachment.content = file.getBytes();
            attachments.save(attachment);
        }
        attachments.flush();
        return attachments.findByProductIdOrderByIdAsc(id);
    }

    @GetMapping("/products/{id}/attachments/{attachmentId}")
    ResponseEntity<byte[]> download(@PathVariable long id, @PathVariable long attachmentId) {
        var file = attachment(id, attachmentId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename, StandardCharsets.UTF_8).build().toString())
                .body(file.content);
    }

    @DeleteMapping("/products/{id}/attachments/{attachmentId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAttachment(@PathVariable long id, @PathVariable long attachmentId, Authentication auth) {
        requireManager(auth);
        remove(attachments, attachment(id, attachmentId));
    }

    private ProductAttachment attachment(long id, long attachmentId) {
        return attachments.findByProductIdAndId(id, attachmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "附件不存在"));
    }

    private void validateCustomer(Customer input, long excludedId) {
        input.name = input.name.strip();
        require(regions, input.regionId);
        if (customers.existsByNameKeyAndIdNot(input.name.toUpperCase(java.util.Locale.ROOT), excludedId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "客户名称已存在");
        }
    }

    private void normalize(Region region) {
        region.name = region.name.strip();
        region.code = region.code.strip().toUpperCase(java.util.Locale.ROOT);
    }

    private void normalize(Employee employee) {
        employee.name = employee.name.strip();
        employee.code = employee.code.strip().toUpperCase(java.util.Locale.ROOT);
    }

    private void normalize(Product product) {
        product.name = product.name.strip();
        product.model = product.model.strip().toUpperCase(java.util.Locale.ROOT);
    }
}
