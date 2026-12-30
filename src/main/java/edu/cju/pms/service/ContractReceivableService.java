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
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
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
    @PersistenceContext
    private EntityManager em;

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
        if (c.getDeliveryDate() != null && c.getDeliveryDate().isBefore(c.getSignedDate())) {
            throw new BizException("交货日期不能早于签订日期");
        }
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
        n2.setApproverRole("TECH_REVIEWER");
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
        SysUser currentUser = AuthContext.get();
        if (currentUser == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        SalesContract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new BizException("合同不存在"));
        if (!"IN_APPROVAL".equals(contract.getApprovalStatus())) {
            throw new BizException("当前合同不在审批中，无法执行审批操作");
        }
        ContractApprovalNode node = approvalRepo.findById(nodeId)
                .orElseThrow(() -> new BizException("审批节点不存在"));
        if (!contractId.equals(node.getContractId())) {
            throw new BizException("审批节点不属于当前合同");
        }
        if (!"PENDING".equals(node.getStatus())) {
            throw new BizException("该审批节点已处理，请勿重复操作");
        }
        List<ContractApprovalNode> allNodes = approvalRepo.findByContractIdOrderByStepOrderAsc(contractId);
        boolean priorAllApproved = allNodes.stream()
                .filter(x -> x.getStepOrder() != null && node.getStepOrder() != null && x.getStepOrder() < node.getStepOrder())
                .allMatch(x -> "APPROVED".equals(x.getStatus()));
        if (!priorAllApproved) {
            throw new BizException("请先等待前置审批节点通过");
        }
        String requiredRole = node.getApproverRole();
        if (requiredRole != null && !requiredRole.isBlank()
                && !requiredRole.equalsIgnoreCase(currentUser.getRole())) {
            throw new BizException(403, "当前账号角色无权审批该节点（需要角色：" + requiredRole + "）");
        }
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
        if (!"APPROVED".equals(c.getApprovalStatus())) {
            throw new BizException("仅审批通过的合同可更新执行动态");
        }
        if (executionStatus != null) c.setExecutionStatus(executionStatus);
        if (design != null) c.setDesignProgress(Math.max(0, Math.min(100, design)));
        if (procurement != null) c.setProcurementProgress(Math.max(0, Math.min(100, procurement)));
        if (machining != null) c.setMachiningProgress(Math.max(0, Math.min(100, machining)));
        if (assembly != null) c.setAssemblyProgress(Math.max(0, Math.min(100, assembly)));
        if (note != null) c.setExecutionNote(note);
        return contractRepo.save(c);
    }

    // ---- 4.4 价格本管理 ----
    private void assertPriceBookWritePermission(String targetDepartment) {
        SysUser currentUser = AuthContext.get();
        if (currentUser == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return;
        }
        Set<String> allowedDepts = Set.of("销售处", "成套处", "外贸处");
        String userDept = currentUser.getDepartment();
        if (userDept == null || !allowedDepts.contains(userDept)) {
            throw new BizException(403, "当前账号无权维护价格本（仅管理员及销售处、成套处、外贸处可维护）");
        }
        if (!userDept.equals(targetDepartment)) {
            throw new BizException(403, "无权跨部门维护价格本（您仅可维护「" + userDept + "」的价格）");
        }
    }

    public List<PriceBookItem> listPriceBook(String department, String category) {
        List<PriceBookItem> all = (department != null && !department.isBlank())
                ? priceBookRepo.findByDepartmentOrderByIdDesc(department)
                : priceBookRepo.findAll();
        if (category == null || category.isBlank()) return all;
        return all.stream().filter(p -> category.equals(p.getProductCategory())).toList();
    }

    @Transactional
    public PriceBookItem savePriceBook(PriceBookItem item) {
        if (item.getProductId() == null || item.getDepartment() == null || item.getDepartment().isBlank() || item.getUnitPrice() == null) {
            throw new BizException("产品、部门和单价不能为空");
        }
        if (item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("部门标准价必须大于 0");
        }
        if (item.getMinDiscountPrice() != null) {
            if (item.getMinDiscountPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException("最低折后底价必须大于 0");
            }
            if (item.getMinDiscountPrice().compareTo(item.getUnitPrice()) > 0) {
                throw new BizException("最低折后底价不能高于部门标准价");
            }
        }
        assertPriceBookWritePermission(item.getDepartment());
        if (item.getId() != null) {
            PriceBookItem oldItem = priceBookRepo.findById(item.getId())
                    .orElseThrow(() -> new BizException("价格条目不存在"));
            assertPriceBookWritePermission(oldItem.getDepartment());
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

    @Transactional
    public void deletePriceBook(Long id) {
        PriceBookItem existing = priceBookRepo.findById(id)
                .orElseThrow(() -> new BizException("价格条目不存在"));
        assertPriceBookWritePermission(existing.getDepartment());
        priceBookRepo.deleteById(id);
    }

    // ---- 4.5 应收账管理 ----
    private BigDecimal defaultZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private SalesContract lockContractForReceivable(Long contractId) {
        if (contractId == null) {
            throw new BizException(400, "关联合同不能为空");
        }
        SalesContract c = em.find(SalesContract.class, contractId, LockModeType.PESSIMISTIC_WRITE);
        if (c == null) {
            throw new BizException(400, "合同不存在");
        }
        return c;
    }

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
        BigDecimal received = defaultZero(p.getReceivedAmount());
        BigDecimal planned = defaultZero(p.getPlannedAmount());
        if (planned.compareTo(BigDecimal.ZERO) > 0 && received.compareTo(planned) >= 0) {
            p.setStatus("PAID");
        } else if (p.getDueDate() != null && p.getDueDate().isBefore(today)) {
            p.setStatus("OVERDUE");
        } else if (received.compareTo(BigDecimal.ZERO) > 0) {
            p.setStatus("PARTIAL");
        } else {
            p.setStatus("UNPAID");
        }
    }

    private BigDecimal reconcileContractPrepayment(Long contractId, LocalDate today) {
        List<ReceivablePlan> plans = planRepo.findByContractIdForUpdate(contractId);
        BigDecimal totalPaid = defaultZero(paymentRepo.sumAmountByContractId(contractId));
        BigDecimal totalAllocated = plans.stream()
                .map(p -> defaultZero(p.getReceivedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = totalPaid.subtract(totalAllocated);
        if (available.compareTo(BigDecimal.ZERO) > 0) {
            for (ReceivablePlan p : plans) {
                if (available.compareTo(BigDecimal.ZERO) <= 0) break;
                BigDecimal owed = defaultZero(p.getPlannedAmount()).subtract(defaultZero(p.getReceivedAmount()));
                if (owed.compareTo(BigDecimal.ZERO) <= 0) continue;
                BigDecimal applied = available.min(owed);
                p.setReceivedAmount(defaultZero(p.getReceivedAmount()).add(applied));
                refreshPlanStatus(p, today);
                planRepo.save(p);
                available = available.subtract(applied);
            }
        }
        return available.max(BigDecimal.ZERO);
    }

    @Transactional
    public ReceivablePlan savePlan(ReceivablePlan plan) {
        if (plan == null || plan.getContractId() == null) {
            throw new BizException(400, "所属合同不能为空");
        }
        if (plan.getStageName() == null || plan.getStageName().isBlank()) {
            throw new BizException(400, "付款阶段名称不能为空");
        }
        if (plan.getDueDate() == null) {
            throw new BizException(400, "应付款日期不能为空");
        }
        if (plan.getPlannedAmount() == null || plan.getPlannedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(400, "计划应收金额必须大于0");
        }

        SalesContract c = lockContractForReceivable(plan.getContractId());
        List<ReceivablePlan> existingPlans = planRepo.findByContractIdForUpdate(c.getId());
        LocalDate today = LocalDate.now();

        ReceivablePlan target;
        if (plan.getId() == null) {
            if (plan.getReceivedAmount() != null && plan.getReceivedAmount().compareTo(BigDecimal.ZERO) != 0) {
                throw new BizException(400, "新建应收计划不允许手动指定已收金额");
            }
            target = plan;
            target.setReceivedAmount(BigDecimal.ZERO);
        } else {
            target = planRepo.findById(plan.getId())
                    .orElseThrow(() -> new BizException(400, "应收计划不存在"));
            if (!target.getContractId().equals(c.getId())) {
                throw new BizException(400, "不允许修改应收计划所属合同");
            }
            if (plan.getPlannedAmount().compareTo(defaultZero(target.getReceivedAmount())) < 0) {
                throw new BizException(400, "计划应收金额不能小于已核销金额");
            }
            target.setStageName(plan.getStageName());
            target.setPlannedAmount(plan.getPlannedAmount());
            target.setDueDate(plan.getDueDate());
            target.setRemark(plan.getRemark());
        }

        BigDecimal otherPlannedSum = existingPlans.stream()
                .filter(p -> target.getId() == null || !p.getId().equals(target.getId()))
                .map(p -> defaultZero(p.getPlannedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal contractTotal = defaultZero(c.getTotalAmount());
        if (contractTotal.compareTo(BigDecimal.ZERO) > 0
                && otherPlannedSum.add(plan.getPlannedAmount()).compareTo(contractTotal) > 0) {
            throw new BizException(400, "合同应收计划总额不能超过合同总金额");
        }

        target.setStageName(plan.getStageName().trim());
        target.setContractCode(c.getContractCode());
        target.setCustomerName(c.getCustomerName());
        target.setDeptName(c.getDeptName());
        target.setRegionName(c.getRegionName());
        refreshPlanStatus(target, today);
        ReceivablePlan saved = planRepo.save(target);

        // 若该合同存在历史预收溢余，补录/调增计划后自动续冲
        reconcileContractPrepayment(c.getId(), today);
        return planRepo.findById(saved.getId()).orElse(saved);
    }

    public List<ReceivablePayment> listPayments(Long contractId) {
        return (contractId != null)
                ? paymentRepo.findByContractIdOrderByPaymentDateDesc(contractId)
                : paymentRepo.findAllByOrderByPaymentDateDesc();
    }

    /**
     * 4.5.2 应收账录入：合同级悲观锁串行化 + 按应付款时间（dueDate）FIFO 自动消账（含历史预收续冲）
     */
    @Transactional
    public ReceivablePayment recordPayment(ReceivablePayment payment) {
        if (payment == null || payment.getContractId() == null || payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(400, "合同及回款金额必须有效且大于0");
        }
        SalesContract c = lockContractForReceivable(payment.getContractId());
        payment.setId(null);
        payment.setContractCode(c.getContractCode());
        payment.setCustomerName(c.getCustomerName());
        if (payment.getPaymentDate() == null) payment.setPaymentDate(LocalDate.now());
        if (payment.getOperatorName() == null || payment.getOperatorName().isBlank()) {
            payment.setOperatorName(AuthContext.getCurrentRealName());
        }

        List<ReceivablePlan> plans = planRepo.findByContractIdForUpdate(c.getId());
        BigDecimal priorPaid = defaultZero(paymentRepo.sumAmountByContractId(c.getId()));
        BigDecimal priorAllocated = plans.stream()
                .map(p -> defaultZero(p.getReceivedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal priorPrepayment = priorPaid.subtract(priorAllocated).max(BigDecimal.ZERO);

        BigDecimal remaining = payment.getAmount().add(priorPrepayment);
        List<String> offsets = new ArrayList<>();
        if (priorPrepayment.compareTo(BigDecimal.ZERO) > 0) {
            offsets.add("合并历史预收¥" + priorPrepayment);
        }
        LocalDate today = LocalDate.now();
        for (ReceivablePlan p : plans) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal owed = defaultZero(p.getPlannedAmount()).subtract(defaultZero(p.getReceivedAmount()));
            if (owed.compareTo(BigDecimal.ZERO) <= 0) continue;
            BigDecimal applied = remaining.min(owed);
            p.setReceivedAmount(defaultZero(p.getReceivedAmount()).add(applied));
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
        List<ReceivablePayment> payments = paymentRepo.findAllByOrderByPaymentDateDesc();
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
                m.put("allocatedReceived", BigDecimal.ZERO);
                m.put("prepaymentBalance", BigDecimal.ZERO);
                m.put("deviation", BigDecimal.ZERO);
                return m;
            });
            row.put("contractTotal", ((BigDecimal) row.get("contractTotal")).add(defaultZero(c.getTotalAmount())));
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
            if (p.getDueDate() == null || !p.getDueDate().isAfter(today)) {
                row.put("dueReceivable", ((BigDecimal) row.get("dueReceivable")).add(defaultZero(p.getPlannedAmount())));
            }
            row.put("allocatedReceived", ((BigDecimal) row.get("allocatedReceived")).add(defaultZero(p.getReceivedAmount())));
        }

        // 实收金额以真实回款流水为准，确保无计划或超额预收款真实入账
        for (ReceivablePayment pay : payments) {
            SalesContract c = contractMap.get(pay.getContractId());
            if (c == null) continue;
            String key = switch (dim) {
                case "FACTORY" -> "重庆水泵厂（全厂汇总）";
                case "DEPT" -> c.getDeptName() == null ? "未分配部门" : c.getDeptName();
                case "REGION" -> c.getRegionName() == null ? "未分配片区" : c.getRegionName();
                default -> c.getContractCode() + " - " + c.getCustomerName();
            };
            Map<String, Object> row = grouped.get(key);
            if (row == null) continue;
            row.put("actualReceived", ((BigDecimal) row.get("actualReceived")).add(defaultZero(pay.getAmount())));
        }

        grouped.values().forEach(row -> {
            BigDecimal due = (BigDecimal) row.get("dueReceivable");
            BigDecimal actual = (BigDecimal) row.get("actualReceived");
            BigDecimal allocated = (BigDecimal) row.get("allocatedReceived");
            row.put("prepaymentBalance", actual.subtract(allocated).max(BigDecimal.ZERO));
            row.put("deviation", due.subtract(actual));
        });

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("dimension", dim);
        res.put("rows", new ArrayList<>(grouped.values()));
        res.put("reminders", reminders);
        return res;
    }
}
