package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.base.*;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BaseInfoService {
    private final CustomerRepository customerRepo;
    private final CustomerContactRepository contactRepo;
    private final SalesRegionRepository regionRepo;
    private final SysUserRepository userRepo;
    private final RegionTransferLogRepository transferLogRepo;
    private final ProductRepository productRepo;
    private final SalesOpportunityRepository oppRepo;
    private final SalesContractRepository contractRepo;
    private final ServiceTicketRepository ticketRepo;
    private final CustomerVisitRepository visitRepo;

    public BaseInfoService(CustomerRepository customerRepo,
                           CustomerContactRepository contactRepo,
                           SalesRegionRepository regionRepo,
                           SysUserRepository userRepo,
                           RegionTransferLogRepository transferLogRepo,
                           ProductRepository productRepo,
                           SalesOpportunityRepository oppRepo,
                           SalesContractRepository contractRepo,
                           ServiceTicketRepository ticketRepo,
                           CustomerVisitRepository visitRepo) {
        this.customerRepo = customerRepo;
        this.contactRepo = contactRepo;
        this.regionRepo = regionRepo;
        this.userRepo = userRepo;
        this.transferLogRepo = transferLogRepo;
        this.productRepo = productRepo;
        this.oppRepo = oppRepo;
        this.contractRepo = contractRepo;
        this.ticketRepo = ticketRepo;
        this.visitRepo = visitRepo;
    }

    // ---- 4.1.1 客户管理 ----
    public List<Customer> listCustomers(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return customerRepo.findAll();
        }
        return customerRepo.findByCustomerNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(keyword, keyword);
    }

    @Transactional
    public Customer saveCustomer(Customer c) {
        if (c.getCustomerName() == null || c.getCustomerName().isBlank()) {
            throw new BizException("客户名称不能为空");
        }
        Optional<Customer> existing = customerRepo.findByCustomerName(c.getCustomerName().trim());
        if (existing.isPresent() && (c.getId() == null || !existing.get().getId().equals(c.getId()))) {
            throw new BizException("客户名称已存在，系统要求客户名称唯一：" + c.getCustomerName());
        }
        c.setCustomerName(c.getCustomerName().trim());
        if (c.getRegionId() != null) {
            regionRepo.findById(c.getRegionId()).ifPresent(r -> c.setRegionName(r.getRegionName()));
        }
        return customerRepo.save(c);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        customerRepo.deleteById(id);
    }

    public Map<String, Object> getCustomerDetail(Long customerId) {
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new BizException("客户不存在"));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("customer", customer);
        map.put("contacts", contactRepo.findByCustomerIdOrderByIdDesc(customerId));
        map.put("opportunities", oppRepo.findByCustomerIdOrderByCreatedAtDesc(customerId));
        map.put("contracts", contractRepo.findByCustomerIdOrderByCreatedAtDesc(customerId));
        map.put("serviceTickets", ticketRepo.findByCustomerIdOrderByCreatedAtDesc(customerId));
        map.put("visits", visitRepo.findByCustomerIdOrderByVisitDateDesc(customerId));
        return map;
    }

    public CustomerContact saveContact(CustomerContact contact) {
        if (contact.getCustomerId() == null) throw new BizException("必须指定所属客户");
        if (contact.getName() == null || contact.getName().isBlank()) throw new BizException("关键人物姓名不能为空");
        return contactRepo.save(contact);
    }

    public void deleteContact(Long id) {
        contactRepo.deleteById(id);
    }

    // ---- 4.1.2 团队信息管理（片区、营销人员、批量调动） ----
    public List<SalesRegion> listRegions() {
        return regionRepo.findAll();
    }

    public SalesRegion saveRegion(SalesRegion r) {
        if (r.getRegionCode() == null || r.getRegionName() == null) {
            throw new BizException("片区编号和名称不能为空");
        }
        return regionRepo.save(r);
    }

    public void deleteRegion(Long id) {
        regionRepo.deleteById(id);
    }

    public List<SysUser> listStaff() {
        return userRepo.findAll();
    }

    @Transactional
    public SysUser saveStaff(SysUser u) {
        if (u.getId() == null) {
            if (u.getUsername() == null || u.getUsername().isBlank()) {
                throw new BizException("登录账号不能为空");
            }
            if (userRepo.findByUsername(u.getUsername()).isPresent()) {
                throw new BizException("登录账号已存在");
            }
            String rawPwd = (u.getPasswordHash() == null || u.getPasswordHash().isBlank()) ? "123456" : u.getPasswordHash();
            u.setPasswordHash(AuthService.sha256(rawPwd));
            if (u.getRole() == null || u.getRole().isBlank()) u.setRole("SALES");
        } else {
            SysUser old = userRepo.findById(u.getId()).orElseThrow(() -> new BizException("员工不存在"));
            u.setPasswordHash(old.getPasswordHash());
            if (u.getUsername() == null || u.getUsername().isBlank()) u.setUsername(old.getUsername());
        }
        if (u.getRegionId() != null) {
            regionRepo.findById(u.getRegionId()).ifPresent(r -> u.setRegionName(r.getRegionName()));
        }
        return userRepo.save(u);
    }

    @Transactional
    public List<RegionTransferLog> batchTransferStaff(List<Long> userIds, Long targetRegionId, String reason) {
        if (userIds == null || userIds.isEmpty()) throw new BizException("请至少选择一名待调动人员");
        SalesRegion target = regionRepo.findById(targetRegionId)
                .orElseThrow(() -> new BizException("目标片区不存在"));
        List<RegionTransferLog> logs = new ArrayList<>();
        for (Long uid : userIds) {
            SysUser user = userRepo.findById(uid).orElseThrow(() -> new BizException("员工不存在: " + uid));
            RegionTransferLog log = new RegionTransferLog();
            log.setUserId(user.getId());
            log.setUserName(user.getRealName());
            log.setFromRegionId(user.getRegionId());
            log.setFromRegionName(user.getRegionName() == null ? "未分配" : user.getRegionName());
            log.setToRegionId(target.getId());
            log.setToRegionName(target.getRegionName());
            log.setOperatorName(AuthContext.getCurrentRealName());
            log.setReason(reason == null || reason.isBlank() ? "片区业务调配" : reason);
            log.setTransferTime(LocalDateTime.now());
            user.setRegionId(target.getId());
            user.setRegionName(target.getRegionName());
            userRepo.save(user);
            logs.add(transferLogRepo.save(log));
        }
        return logs;
    }

    public List<RegionTransferLog> listTransferLogs() {
        return transferLogRepo.findTop50ByOrderByTransferTimeDesc();
    }

    // ---- 4.1.3 产品管理 & 4.2.3 库存 & 4.2.5 降库 ----
    public List<Product> listProducts(String category, String keyword) {
        List<Product> list = (category != null && !category.isBlank())
                ? productRepo.findByCategoryOrderByIdDesc(category)
                : productRepo.findAll();
        if (keyword == null || keyword.isBlank()) return list;
        String kw = keyword.toLowerCase();
        return list.stream().filter(p ->
                (p.getName() != null && p.getName().toLowerCase().contains(kw)) ||
                (p.getModelCode() != null && p.getModelCode().toLowerCase().contains(kw)) ||
                (p.getMaterial() != null && p.getMaterial().toLowerCase().contains(kw))
        ).toList();
    }

    public Product saveProduct(Product p) {
        if (p.getName() == null || p.getModelCode() == null) {
            throw new BizException("产品名称和型号不能为空");
        }
        if (Boolean.TRUE.equals(p.getIsStagnant()) && p.getStagnantPrice() == null && p.getBasePrice() != null) {
            p.setStagnantPrice(p.getBasePrice().multiply(new BigDecimal("0.75")));
        }
        if (p.getClearanceStatus() == null || p.getClearanceStatus().isBlank()) {
            p.setClearanceStatus("AVAILABLE");
        }
        return productRepo.save(p);
    }

    public void deleteProduct(Long id) {
        productRepo.deleteById(id);
    }

    public List<Product> searchStagnantProducts(Double minCaliber, Double maxCaliber,
                                                Double minPower, Double maxPower,
                                                Double minFlow, Double maxFlow,
                                                Double minHead, Double maxHead,
                                                String material,
                                                Double minInlet, Double maxOutlet,
                                                boolean includeCleared,
                                                String category) {
        List<Product> base = includeCleared
                ? productRepo.findByIsStagnantTrueOrderByIdDesc()
                : productRepo.findByIsStagnantTrueAndClearanceStatusOrderByIdDesc("AVAILABLE");
        return base.stream().filter(p -> {
            if (category != null && !category.isBlank() && !category.equals(p.getCategory())) return false;
            if (minCaliber != null && (p.getCaliber() == null || p.getCaliber() < minCaliber)) return false;
            if (maxCaliber != null && (p.getCaliber() == null || p.getCaliber() > maxCaliber)) return false;
            if (minPower != null && (p.getMotorPower() == null || p.getMotorPower() < minPower)) return false;
            if (maxPower != null && (p.getMotorPower() == null || p.getMotorPower() > maxPower)) return false;
            if (minFlow != null && (p.getFlowRate() == null || p.getFlowRate() < minFlow)) return false;
            if (maxFlow != null && (p.getFlowRate() == null || p.getFlowRate() > maxFlow)) return false;
            if (minHead != null && (p.getHead() == null || p.getHead() < minHead)) return false;
            if (maxHead != null && (p.getHead() == null || p.getHead() > maxHead)) return false;
            if (material != null && !material.isBlank() &&
                    (p.getMaterial() == null || !p.getMaterial().toLowerCase().contains(material.toLowerCase()))) return false;
            if (minInlet != null && (p.getInletPressure() == null || p.getInletPressure() < minInlet)) return false;
            if (maxOutlet != null && (p.getOutletPressure() == null || p.getOutletPressure() > maxOutlet)) return false;
            return true;
        }).toList();
    }

    @Transactional
    public Product updateStagnantPrice(Long productId, BigDecimal stagnantPrice) {
        Product p = productRepo.findById(productId).orElseThrow(() -> new BizException("产品不存在"));
        p.setIsStagnant(true);
        p.setStagnantPrice(stagnantPrice);
        return productRepo.save(p);
    }

    @Transactional
    public Product clearStagnantProduct(Long productId) {
        Product p = productRepo.findById(productId).orElseThrow(() -> new BizException("呆滞产品不存在"));
        if (!Boolean.TRUE.equals(p.getIsStagnant())) {
            throw new BizException("该产品不属于呆滞库存");
        }
        if ("CLEARED".equals(p.getClearanceStatus())) {
            throw new BizException("该呆滞产品已被其他销售人员锁定降库，不可重复降库");
        }
        p.setClearanceStatus("CLEARED");
        p.setClearedBy(AuthContext.getCurrentRealName());
        return productRepo.save(p);
    }
}
