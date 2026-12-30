package edu.cju.pms.controller;

import edu.cju.pms.common.Result;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.entity.sales.SalesOpportunity;
import edu.cju.pms.entity.service.ServiceTicket;
import edu.cju.pms.repository.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final CustomerRepository customerRepo;
    private final SalesRegionRepository regionRepo;
    private final ProductRepository productRepo;
    private final SalesOpportunityRepository oppRepo;
    private final SalesContractRepository contractRepo;
    private final ReceivablePlanRepository planRepo;
    private final ReceivablePaymentRepository paymentRepo;
    private final ServiceTicketRepository ticketRepo;
    private final IotTelemetryRepository telemetryRepo;
    private final CompanyNoticeRepository noticeRepo;

    public DashboardController(CustomerRepository customerRepo,
                               SalesRegionRepository regionRepo,
                               ProductRepository productRepo,
                               SalesOpportunityRepository oppRepo,
                               SalesContractRepository contractRepo,
                               ReceivablePlanRepository planRepo,
                               ReceivablePaymentRepository paymentRepo,
                               ServiceTicketRepository ticketRepo,
                               IotTelemetryRepository telemetryRepo,
                               CompanyNoticeRepository noticeRepo) {
        this.customerRepo = customerRepo;
        this.regionRepo = regionRepo;
        this.productRepo = productRepo;
        this.oppRepo = oppRepo;
        this.contractRepo = contractRepo;
        this.planRepo = planRepo;
        this.paymentRepo = paymentRepo;
        this.ticketRepo = ticketRepo;
        this.telemetryRepo = telemetryRepo;
        this.noticeRepo = noticeRepo;
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        List<SalesOpportunity> opps = oppRepo.findAll();
        List<SalesContract> contracts = contractRepo.findAll();
        List<ReceivablePlan> plans = planRepo.findAll();
        List<ServiceTicket> tickets = ticketRepo.findAll();

        BigDecimal contractTotal = contracts.stream()
                .map(c -> c.getTotalAmount() == null ? BigDecimal.ZERO : c.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal receivedTotal = paymentRepo.sumAllAmount();
        if (receivedTotal == null) receivedTotal = BigDecimal.ZERO;
        LocalDate today = LocalDate.now();
        BigDecimal overdueTotal = plans.stream()
                .filter(p -> {
                    BigDecimal planned = p.getPlannedAmount() == null ? BigDecimal.ZERO : p.getPlannedAmount();
                    BigDecimal received = p.getReceivedAmount() == null ? BigDecimal.ZERO : p.getReceivedAmount();
                    return p.getDueDate() != null && p.getDueDate().isBefore(today) && received.compareTo(planned) < 0;
                })
                .map(p -> (p.getPlannedAmount() == null ? BigDecimal.ZERO : p.getPlannedAmount())
                        .subtract(p.getReceivedAmount() == null ? BigDecimal.ZERO : p.getReceivedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long stagnantAvailable = productRepo.findByIsStagnantTrueAndClearanceStatusOrderByIdDesc("AVAILABLE").size();
        long stagnantCleared = productRepo.findByIsStagnantTrueAndClearanceStatusOrderByIdDesc("CLEARED").size();
        long openTickets = tickets.stream().filter(t -> !"CLOSED".equals(t.getStatus())).count();
        long alarmCount = telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc().size();

        Map<String, Long> oppFunnel = new LinkedHashMap<>();
        oppFunnel.put("DRAFT", opps.stream().filter(o -> "DRAFT".equals(o.getStatus())).count());
        oppFunnel.put("SUBMITTED", opps.stream().filter(o -> "SUBMITTED".equals(o.getStatus())).count());
        oppFunnel.put("TRACKING", opps.stream().filter(o -> "TRACKING".equals(o.getStatus())).count());
        oppFunnel.put("WON", opps.stream().filter(o -> "WON".equals(o.getStatus())).count());
        oppFunnel.put("CLOSED", opps.stream().filter(o -> "CLOSED".equals(o.getStatus())).count());

        Map<String, BigDecimal> deptContractAmount = new LinkedHashMap<>();
        for (SalesContract c : contracts) {
            String d = c.getDeptName() == null ? "销售处" : c.getDeptName();
            deptContractAmount.merge(d, c.getTotalAmount() == null ? BigDecimal.ZERO : c.getTotalAmount(), BigDecimal::add);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customerCount", customerRepo.count());
        data.put("regionCount", regionRepo.count());
        data.put("productCount", productRepo.count());
        data.put("opportunityCount", opps.size());
        data.put("contractCount", contracts.size());
        data.put("contractTotal", contractTotal);
        data.put("receivedTotal", receivedTotal);
        data.put("overdueTotal", overdueTotal);
        data.put("stagnantAvailable", stagnantAvailable);
        data.put("stagnantCleared", stagnantCleared);
        data.put("openTickets", openTickets);
        data.put("alarmCount", alarmCount);
        data.put("oppFunnel", oppFunnel);
        data.put("deptContractAmount", deptContractAmount);
        data.put("recentNotices", noticeRepo.findAllByOrderByPublishedAtDesc().stream().limit(4).toList());
        data.put("recentAlarms", telemetryRepo.findTop50ByIsAlarmTrueOrderByRecordedAtDesc().stream().limit(5).toList());
        return Result.ok(data);
    }
}
