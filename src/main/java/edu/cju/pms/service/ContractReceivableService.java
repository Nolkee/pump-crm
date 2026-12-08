package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.base.Customer;
import edu.cju.pms.entity.base.Product;
import edu.cju.pms.entity.contract.ContractApprovalNode;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.price.PriceBookItem;
import edu.cju.pms.entity.receivable.ReceivablePayment;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ContractReceivableService {
    private final SalesContractRepository contractRepo;
    private final ContractApprovalNodeRepository approvalRepo;
    private final PriceBookRepository priceBookRepo;
    private final ReceivablePlanRepository planRepo;
    private final ReceivablePaymentRepository paymentRepo;
    private final SalesOpportunityRepository oppRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    public ContractReceivableService(SalesContractRepository contractRepo,
                                     ContractApprovalNodeRepository approvalRepo,
                                     PriceBookRepository priceBookRepo,
                                     ReceivablePlanRepository planRepo,
                                     ReceivablePaymentRepository paymentRepo,
                                     SalesOpportunityRepository oppRepo,
                                     CustomerRepository customerRepo,
                                     ProductRepository productRepo) {
        this.contractRepo = contractRepo;
        this.approvalRepo = approvalRepo;
        this.priceBookRepo = priceBookRepo;
        this.planRepo = planRepo;
        this.paymentRepo = paymentRepo;
        this.oppRepo = oppRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
    }

    // ---- 4.3 合同管理 ----
    public List<SalesContract> listContracts(String keyword) {
        List<SalesContract> all = contractRepo.findAllByOrderByCreatedAtDesc();
        if (keyword == null || keyword.isBlank()) return all;
        String kw = keyword.toLowerCase();
        return all.stream().filter(c ->
                (c.getContractCode() != null && c.getContractCode().toLowerCase().contains(kw)) ||
                (c.getContractName() != null && c.getContractName().toLowerCase().contains(kw)) ||
                (c.getCustomerName() != null && c.getCustomerName().toLowerCase().contains(kw))
        ).toList();
    }

    @Transactional
    public SalesContract saveContract(SalesContract c) {
        if (c.getCustomerId() != null) {
            Customer cust = customerRepo.findById(c.getCustomerId())
                    .orElseThrow(() -> new BizException("签订合同必须采用正式客户档案"));
            c.setCustomerName(cust.getCustomerName());
            c.setRegionId(cust.getRegionId());
            c.setRegionName(cust.getRegionName());
        } else if (c.getCustomerName() == null || c.getCustomerName().isBlank()) {
            throw new BizException("必须指定正式客户名称");
        }
        if (c.getContractCode() == null || c.getContractCode().isBlank()) {
            c.setContractCode("HT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }
        if (c.getCreatorName() == null || c.getCreatorName().isBlank()) {
            c.setCreatorName(AuthContext.getCurrentRealName());
        }
        if (c.getSignedDate() == null) c.setSignedDate(LocalDate.now());
        SalesContract saved = contractRepo.save(c);

        // 关联机会自动关闭（4.2.6 规则：已中标录入合同后自动将机会改为已关闭）
        if (saved.getOpportunityId() != null) {
            oppRepo.findById(saved.getOpportunityId()).ifPresent(opp -> {
                if (!"CLOSED".equals(opp.getStatus())) {
                    opp.setStatus("CLOSED");
                    opp.setCloseReason("已签订正式合同：" + saved.getContractCode());
                    opp.setUpdatedAt(LocalDateTime.now());
                    oppRepo.save(opp);
                }
            });
        }
        // 关联降库产品写入合同ID
        if (saved.getClearanceProductIds() != null && !saved.getClearanceProductIds().isBlank()) {
            for (String pidStr : saved.getClearanceProductIds().split(",")) {
                try {
                    Long pid = Long.parseLong(pidStr.trim());
                    productRepo.findById(pid).ifPresent(p -> {
                        p.setClearanceStatus("CLEARED");
                        p.setClearedContractId(saved.getId());
                        productRepo.save(p);
                    });
                } catch (NumberFormatException ignored) {}
            }
        }
        return saved;
    }

    @Transactional
    public List<ContractApprovalNode> submitContractForApproval(Long contractId, List<ContractApprovalNode> nodes) {
        SalesContract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new BizException("合同不存在"));
        approvalRepo.deleteByContractId(contractId);
        List<ContractApprovalNode> targetNodes = (nodes != null && !nodes.isEmpty()) ? nodes : defaultApprovalNodes();
        List<ContractApprovalNode> saved = new ArrayList<>();
        int step = 1;
        for (ContractApprovalNode n : targetNodes) {
            n.setId(null);
            n.setContractId(contractId);
            n.setStepOrder(step++);
            n.setStatus("PENDING");
            n.setHandledAt(null);
            saved.add(approvalRepo.save(n));
        }
        contract.setApprovalStatus("IN_APPROVAL");
        contract.setCurrentStepIndex(1);
        contractRepo.save(contract);
        return saved;
    }

    private List<ContractApprovalNode> defaultApprovalNodes() {
        ContractApprovalNode n1 = new ContractApprovalNode();
        n1.setNodeName("片区经理初审");
        n1.setApproverName("张明远");
        n1.setApproverRole("REGION_MANAGER");
        ContractApprovalNode n2 = new ContractApprovalNode();
        n2.setNodeName("技术与价格评审");
        n2.setApproverName("李建国");
        n2.setApproverRole("ADMIN");
        ContractApprovalNode n3 = new ContractApprovalNode();
        n3.setNodeName("市场部总监终审");
        n3.setApproverName("殷佳斌");
        n3.setApproverRole("ADMIN");
        return List.of(n1, n2, n3);
    }

    public List<ContractApprovalNode> getApprovalNodes(Long contractId) {
        return approvalRepo.findByContractIdOrderByStepOrderAsc(contractId);
    }

    @Transactional
    public SalesContract handleApproval(Long contractId, Long nodeId, boolean approved, String comment) {
        SalesContract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new BizException("合同不存在"));
        ContractApprovalNode node = approvalRepo.findById(nodeId)
                .orElseThrow(() -> new BizException("审批节点不存在"));
        node.setStatus(approved ? "APPROVED" : "REJECTED");
        node.setComment(comment);
        node.setHandledAt(LocalDateTime.now());
        approvalRepo.save(node);

        if (!approved) {
            contract.setApprovalStatus("REJECTED");
        } else {
            List<ContractApprovalNode> all = approvalRepo.findByContractIdOrderByStepOrderAsc(contractId);
            boolean allApproved = all.stream().allMatch(x -> "APPROVED".equals(x.getStatus()));
            if (allApproved) {
                contract.setApprovalStatus("APPROVED");
                if ("NOT_STARTED".equals(contract.getExecutionStatus())) {
                    contract.setExecutionStatus("DESIGN");
                }
            } else {
                int nextStep = all.stream().filter(x -> "PENDING".equals(x.getStatus()))
                        .mapToInt(ContractApprovalNode::getStepOrder).min().orElse(all.size());
                contract.setCurrentStepIndex(nextStep);
            }
        }
        return contractRepo.save(contract);
    }

    @Transactional
    public SalesContract updateExecution(Long contractId, String executionStatus,
                                         Integer design, Integer procurement, Integer machining, Integer assembly,
                                         String note) {
        SalesContract c = contractRepo.findById(contractId).orElseThrow(() -> new BizException("合同不存在"));
        if (executionStatus != null) c.setExecutionStatus(executionStatus);
        if (design != null) c.setDesignProgress(Math.max(0, Math.min(100, design)));
        if (procurement != null) c.setProcurementProgress(Math.max(0, Math.min(100, procurement)));
        if (machining != null) c.setMachiningProgress(Math.max(0, Math.min(100, machining)));
        if (assembly != null) c.setAssemblyProgress(Math.max(0, Math.min(100, assembly)));
        if (note != null) c.setExecutionNote(note);
        return contractRepo.save(c);
    }

    // ---- 4.4 价格本管理 ----
    public List<PriceBookItem> listPriceBook(String department, String category) {
        List<PriceBookItem> all = (department != null && !department.isBlank())
                ? priceBookRepo.findByDepartmentOrderByIdDesc(department)
                : priceBookRepo.findAll();
        if (category == null || category.isBlank()) return all;
        return all.stream().filter(p -> category.equals(p.getProductCategory())).toList();
    }

    @Transactional
    public PriceBookItem savePriceBook(PriceBookItem item) {
        if (item.getProductId() == null || item.getDepartment() == null || item.getUnitPrice() == null) {
            throw new BizException("产品、部门和单价不能为空");
        }
        Product prod = productRepo.findById(item.getProductId())
                .orElseThrow(() -> new BizException("产品不存在"));
        item.setProductName(prod.getName());
        item.setProductModel(prod.getModelCode());
        item.setProductCategory(prod.getCategory());
        Optional<PriceBookItem> existing = priceBookRepo.findByProductIdAndDepartment(item.getProductId(), item.getDepartment());
        if (existing.isPresent() && (item.getId() == null || !existing.get().getId().equals(item.getId()))) {
            throw new BizException("该部门已存在此产品的价格条目，请直接修改");
        }
        if (item.getEffectiveDate() == null) item.setEffectiveDate(LocalDate.now());
        item.setUpdatedBy(AuthContext.getCurrentRealName());
        item.setUpdatedAt(LocalDateTime.now());
        return priceBookRepo.save(item);
    }

    public void deletePriceBook(Long id) {
        priceBookRepo.deleteById(id);
    }

    // ---- 4.5 应收账管理 ----
    public List<ReceivablePlan> listPlans(Long contractId) {
        List<ReceivablePlan> plans = (contractId != null)
                ? planRepo.findByContractIdOrderByDueDateAsc(contractId)
                : planRepo.findAllByOrderByDueDateAsc();
        LocalDate today = LocalDate.now();
        for (ReceivablePlan p : plans) {
            refreshPlanStatus(p, today);
        }
        return plans;
    }

    private void refreshPlanStatus(ReceivablePlan p, LocalDate today) {
        if (p.getReceivedAmount().compareTo(p.getPlannedAmount()) >= 0) {
            p.setStatus("PAID");
        } else if (p.getDueDate() != null && p.getDueDate().isBefore(today)) {
            p.setStatus("OVERDUE");
        } else if (p.getReceivedAmount().compareTo(BigDecimal.ZERO) > 0) {
            p.setStatus("PARTIAL");
        } else {
            p.setStatus("UNPAID");
        }
    }

    @Transactional
    public ReceivablePlan savePlan(ReceivablePlan plan) {
        SalesContract c = contractRepo.findById(plan.getContractId())
                .orElseThrow(() -> new BizException("合同不存在"));
        plan.setContractCode(c.getContractCode());
        plan.setCustomerName(c.getCustomerName());
        plan.setDeptName(c.getDeptName());
        plan.setRegionName(c.getRegionName());
        if (plan.getReceivedAmount() == null) plan.setReceivedAmount(BigDecimal.ZERO);
        refreshPlanStatus(plan, LocalDate.now());
        return planRepo.save(plan);
    }

    public List<ReceivablePayment> listPayments(Long contractId) {
        return (contractId != null)
                ? paymentRepo.findByContractIdOrderByPaymentDateDesc(contractId)
                : paymentRepo.findAllByOrderByPaymentDateDesc();
    }

    /**
     * 4.5.2 应收账录入：系统自动按应付款时间（dueDate）先后顺序进行消应收账处理
     */
    @Transactional
    public ReceivablePayment recordPayment(ReceivablePayment payment) {
        if (payment.getContractId() == null || payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("合同及回款金额必须有效且大于0");
        }
        SalesContract c = contractRepo.findById(payment.getContractId())
                .orElseThrow(() -> new BizException("合同不存在"));
        payment.setContractCode(c.getContractCode());
        payment.setCustomerName(c.getCustomerName());
        if (payment.getPaymentDate() == null) payment.setPaymentDate(LocalDate.now());
        if (payment.getOperatorName() == null || payment.getOperatorName().isBlank()) {
            payment.setOperatorName(AuthContext.getCurrentRealName());
        }

        List<ReceivablePlan> plans = planRepo.findByContractIdOrderByDueDateAsc(c.getId());
        BigDecimal remaining = payment.getAmount();
        List<String> offsets = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (ReceivablePlan p : plans) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal owed = p.getPlannedAmount().subtract(p.getReceivedAmount());
            if (owed.compareTo(BigDecimal.ZERO) <= 0) continue;
            BigDecimal applied = remaining.min(owed);
            p.setReceivedAmount(p.getReceivedAmount().add(applied));
            refreshPlanStatus(p, today);
            planRepo.save(p);
            remaining = remaining.subtract(applied);
            offsets.add(p.getStageName() + "(到期" + p.getDueDate() + ")消账¥" + applied);
        }
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            offsets.add("预收溢余¥" + remaining);
        }
        payment.setOffsetDetail(offsets.isEmpty() ? "未配置应收计划，记入合同总回款" : String.join("；", offsets));
        return paymentRepo.save(payment);
    }

    /**
     * 4.5.3 应收账提醒与多维度统计对比（全厂 / 部门 / 片区 / 合同）
     */
    public Map<String, Object> getReceivableAnalytics(String dimension) {
        List<SalesContract> contracts = contractRepo.findAll();
        List<ReceivablePlan> plans = planRepo.findAllByOrderByDueDateAsc();
        LocalDate today = LocalDate.now();
        LocalDate soon = today.plusDays(15);

        List<ReceivablePlan> reminders = new ArrayList<>();
        for (ReceivablePlan p : plans) {
            refreshPlanStatus(p, today);
            if (!"PAID".equals(p.getStatus()) && p.getDueDate() != null && !p.getDueDate().isAfter(soon)) {
                reminders.add(p);
            }
        }

        String dim = (dimension == null || dimension.isBlank()) ? "CONTRACT" : dimension.toUpperCase();
        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();

        for (SalesContract c : contracts) {
            String key = switch (dim) {
                case "FACTORY" -> "重庆水泵厂（全厂汇总）";
                case "DEPT" -> c.getDeptName() == null ? "未分配部门" : c.getDeptName();
                case "REGION" -> c.getRegionName() == null ? "未分配片区" : c.getRegionName();
                default -> c.getContractCode() + " - " + c.getCustomerName();
            };
            Map<String, Object> row = grouped.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("label", k);
                m.put("contractId", "CONTRACT".equals(dim) ? c.getId() : null);
                m.put("contractTotal", BigDecimal.ZERO);
                m.put("dueReceivable", BigDecimal.ZERO);
                m.put("actualReceived", BigDecimal.ZERO);
                m.put("deviation", BigDecimal.ZERO);
                return m;
            });
            row.put("contractTotal", ((BigDecimal) row.get("contractTotal")).add(c.getTotalAmount() == null ? BigDecimal.ZERO : c.getTotalAmount()));
        }

        Map<Long, SalesContract> contractMap = new HashMap<>();
        contracts.forEach(c -> contractMap.put(c.getId(), c));

        for (ReceivablePlan p : plans) {
            SalesContract c = contractMap.get(p.getContractId());
            if (c == null) continue;
            String key = switch (dim) {
                case "FACTORY" -> "重庆水泵厂（全厂汇总）";
                case "DEPT" -> c.getDeptName() == null ? "未分配部门" : c.getDeptName();
                case "REGION" -> c.getRegionName() == null ? "未分配片区" : c.getRegionName();
                default -> c.getContractCode() + " - " + c.getCustomerName();
            };
            Map<String, Object> row = grouped.get(key);
            if (row == null) continue;
            // 目前应收金额：截止今天到期或已收的计划总额
            if (p.getDueDate() == null || !p.getDueDate().isAfter(today)) {
                row.put("dueReceivable", ((BigDecimal) row.get("dueReceivable")).add(p.getPlannedAmount()));
            }
            row.put("actualReceived", ((BigDecimal) row.get("actualReceived")).add(p.getReceivedAmount()));
        }

        grouped.values().forEach(row -> {
            BigDecimal due = (BigDecimal) row.get("dueReceivable");
            BigDecimal actual = (BigDecimal) row.get("actualReceived");
            row.put("deviation", due.subtract(actual));
        });

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("dimension", dim);
        res.put("rows", new ArrayList<>(grouped.values()));
        res.put("reminders", reminders);
        return res;
    }
}
