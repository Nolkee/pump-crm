package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.base.Customer;
import edu.cju.pms.entity.sales.*;
import edu.cju.pms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SalesBusinessService {
    private final CustomerVisitRepository visitRepo;
    private final SalesOpportunityRepository oppRepo;
    private final OpportunityTrackRepository trackRepo;
    private final SalesQuoteRepository quoteRepo;
    private final BidRecordRepository bidRepo;
    private final CustomerRepository customerRepo;

    public SalesBusinessService(CustomerVisitRepository visitRepo,
                                SalesOpportunityRepository oppRepo,
                                OpportunityTrackRepository trackRepo,
                                SalesQuoteRepository quoteRepo,
                                BidRecordRepository bidRepo,
                                CustomerRepository customerRepo) {
        this.visitRepo = visitRepo;
        this.oppRepo = oppRepo;
        this.trackRepo = trackRepo;
        this.quoteRepo = quoteRepo;
        this.bidRepo = bidRepo;
        this.customerRepo = customerRepo;
    }

    // ---- 4.2.1 客户来访管理 ----
    public List<CustomerVisit> listVisits(String keyword) {
        List<CustomerVisit> all = visitRepo.findAllByOrderByVisitDateDesc();
        if (keyword == null || keyword.isBlank()) return all;
        String kw = keyword.toLowerCase();
        return all.stream().filter(v ->
                (v.getCompanyName() != null && v.getCompanyName().toLowerCase().contains(kw)) ||
                (v.getRegionName() != null && v.getRegionName().toLowerCase().contains(kw)) ||
                (v.getIndustry() != null && v.getIndustry().toLowerCase().contains(kw))
        ).toList();
    }

    public CustomerVisit saveVisit(CustomerVisit v) {
        if (v.getCustomerId() != null) {
            customerRepo.findById(v.getCustomerId()).ifPresent(c -> {
                v.setCompanyName(c.getCustomerName());
                if (v.getRegionName() == null || v.getRegionName().isBlank()) v.setRegionName(c.getRegionName());
                if (v.getIndustry() == null || v.getIndustry().isBlank()) v.setIndustry(c.getIndustry());
                if (v.getCompanyAddress() == null || v.getCompanyAddress().isBlank()) v.setCompanyAddress(c.getAddress());
            });
        }
        if (v.getCompanyName() == null || v.getCompanyName().isBlank()) {
            throw new BizException("来访单位名称不能为空");
        }
        if (v.getVisitDate() == null) v.setVisitDate(LocalDate.now());
        if (v.getReceptionUser() == null || v.getReceptionUser().isBlank()) {
            v.setReceptionUser(AuthContext.getCurrentRealName());
        }
        return visitRepo.save(v);
    }

    public void deleteVisit(Long id) {
        visitRepo.deleteById(id);
    }

    // ---- 4.2.2 销售机会管理 ----
    public List<SalesOpportunity> listOpportunities(String status, String keyword) {
        List<SalesOpportunity> list = (status != null && !status.isBlank())
                ? oppRepo.findByStatusOrderByCreatedAtDesc(status)
                : oppRepo.findAllByOrderByCreatedAtDesc();
        if (keyword == null || keyword.isBlank()) return list;
        String kw = keyword.toLowerCase();
        return list.stream().filter(o ->
                (o.getOppName() != null && o.getOppName().toLowerCase().contains(kw)) ||
                (o.getCustomerName() != null && o.getCustomerName().toLowerCase().contains(kw)) ||
                (o.getOppCode() != null && o.getOppCode().toLowerCase().contains(kw))
        ).toList();
    }

    @Transactional
    public SalesOpportunity saveOpportunity(SalesOpportunity opp) {
        if (opp.getId() != null) {
            SalesOpportunity old = oppRepo.findById(opp.getId())
                    .orElseThrow(() -> new BizException("销售机会不存在"));
            if (!"DRAFT".equals(old.getStatus())) {
                throw new BizException("已提交的销售机会不可修改（需求规范4.2.2.1）");
            }
            opp.setOppCode(old.getOppCode());
            opp.setCreatedAt(old.getCreatedAt());
            opp.setStatus(old.getStatus());
        } else {
            if (opp.getOppCode() == null || opp.getOppCode().isBlank()) {
                opp.setOppCode("OPP-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
            }
            opp.setStatus("DRAFT");
            opp.setCreatorName(AuthContext.getCurrentRealName());
        }
        if (opp.getCustomerId() != null) {
            Customer c = customerRepo.findById(opp.getCustomerId()).orElse(null);
            if (c != null) {
                opp.setCustomerName(c.getCustomerName());
                opp.setTemporaryCustomer(false);
                if (opp.getOriginRegionName() == null || opp.getOriginRegionName().isBlank()) {
                    opp.setOriginRegionId(c.getRegionId());
                    opp.setOriginRegionName(c.getRegionName());
                }
            }
        } else {
            opp.setTemporaryCustomer(true);
        }
        opp.setUpdatedAt(LocalDateTime.now());
        return oppRepo.save(opp);
    }

    @Transactional
    public void deleteOpportunity(Long id) {
        SalesOpportunity opp = oppRepo.findById(id).orElseThrow(() -> new BizException("销售机会不存在"));
        if (!"DRAFT".equals(opp.getStatus())) {
            throw new BizException("已提交的销售机会不可删除（需求规范4.2.2.1）");
        }
        oppRepo.deleteById(id);
    }

    @Transactional
    public SalesOpportunity submitOpportunity(Long id) {
        SalesOpportunity opp = oppRepo.findById(id).orElseThrow(() -> new BizException("销售机会不存在"));
        if (!"DRAFT".equals(opp.getStatus())) {
            throw new BizException("当前状态不可重复提交");
        }
        opp.setStatus("SUBMITTED");
        opp.setUpdatedAt(LocalDateTime.now());
        return oppRepo.save(opp);
    }

    @Transactional
    public SalesOpportunity transferRegions(Long id, List<String> regionNames) {
        SalesOpportunity opp = oppRepo.findById(id).orElseThrow(() -> new BizException("销售机会不存在"));
        Set<String> merged = new LinkedHashSet<>();
        if (opp.getSharedRegionNames() != null && !opp.getSharedRegionNames().isBlank()) {
            merged.addAll(Arrays.asList(opp.getSharedRegionNames().split(",")));
        }
        if (regionNames != null) {
            regionNames.stream().filter(s -> s != null && !s.isBlank()).forEach(merged::add);
        }
        opp.setSharedRegionNames(String.join(",", merged));
        if ("SUBMITTED".equals(opp.getStatus())) opp.setStatus("TRACKING");
        opp.setUpdatedAt(LocalDateTime.now());
        return oppRepo.save(opp);
    }

    @Transactional
    public SalesOpportunity assignStaff(Long id, List<String> staffNames) {
        SalesOpportunity opp = oppRepo.findById(id).orElseThrow(() -> new BizException("销售机会不存在"));
        if (staffNames == null || staffNames.isEmpty()) throw new BizException("请至少选择一名销售人员");
        opp.setAssignedUserNames(String.join(",", staffNames));
        if ("SUBMITTED".equals(opp.getStatus())) opp.setStatus("TRACKING");
        opp.setUpdatedAt(LocalDateTime.now());
        return oppRepo.save(opp);
    }

    @Transactional
    public SalesOpportunity closeOpportunity(Long id, String reason) {
        SalesOpportunity opp = oppRepo.findById(id).orElseThrow(() -> new BizException("销售机会不存在"));
        opp.setStatus("CLOSED");
        opp.setCloseReason(reason == null || reason.isBlank() ? "领导评估关闭" : reason);
        opp.setUpdatedAt(LocalDateTime.now());
        return oppRepo.save(opp);
    }

    public List<OpportunityTrack> listTracks(Long oppId) {
        return trackRepo.findByOpportunityIdOrderByTrackTimeDesc(oppId);
    }

    @Transactional
    public OpportunityTrack addTrack(Long oppId, OpportunityTrack track) {
        SalesOpportunity opp = oppRepo.findById(oppId).orElseThrow(() -> new BizException("销售机会不存在"));
        if ("CLOSED".equals(opp.getStatus())) {
            throw new BizException("该销售机会已关闭，无法继续录入跟踪");
        }
        track.setOpportunityId(oppId);
        if (track.getTrackerName() == null || track.getTrackerName().isBlank()) {
            track.setTrackerName(AuthContext.getCurrentRealName());
        }
        track.setTrackTime(LocalDateTime.now());
        if ("SUBMITTED".equals(opp.getStatus())) {
            opp.setStatus("TRACKING");
            opp.setUpdatedAt(LocalDateTime.now());
            oppRepo.save(opp);
        }
        return trackRepo.save(track);
    }

    // ---- 4.2.4 销售报价管理 ----
    public List<SalesQuote> listQuotes() {
        return quoteRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public SalesQuote saveQuote(SalesQuote q) {
        if (q.getQuoteCode() == null || q.getQuoteCode().isBlank()) {
            q.setQuoteCode("QT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }
        if (q.getOpportunityId() != null) {
            oppRepo.findById(q.getOpportunityId()).ifPresent(o -> {
                q.setOpportunityName(o.getOppName());
                if (q.getCustomerName() == null || q.getCustomerName().isBlank()) {
                    q.setCustomerName(o.getCustomerName());
                }
            });
        }
        if (q.getDiscountRate() == null || q.getDiscountRate() <= 0) q.setDiscountRate(1.0);
        if (q.getTotalAmount() == null) q.setTotalAmount(BigDecimal.ZERO);
        q.setFinalAmount(q.getTotalAmount()
                .multiply(BigDecimal.valueOf(q.getDiscountRate()))
                .setScale(2, RoundingMode.HALF_UP));
        if (q.getValidUntil() == null) q.setValidUntil(LocalDate.now().plusDays(30));
        if (q.getCreatorName() == null || q.getCreatorName().isBlank()) {
            q.setCreatorName(AuthContext.getCurrentRealName());
        }
        return quoteRepo.save(q);
    }

    public void deleteQuote(Long id) {
        quoteRepo.deleteById(id);
    }

    // ---- 4.2.6 投标管理 ----
    public List<BidRecord> listBids() {
        return bidRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public BidRecord saveBid(BidRecord bid) {
        if (bid.getBidCode() == null || bid.getBidCode().isBlank()) {
            bid.setBidCode("BID-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }
        if (bid.getOpportunityId() != null) {
            oppRepo.findById(bid.getOpportunityId()).ifPresent(o -> bid.setOpportunityName(o.getOppName()));
        }
        if (bid.getCreatorName() == null || bid.getCreatorName().isBlank()) {
            bid.setCreatorName(AuthContext.getCurrentRealName());
        }
        if (bid.getApprovalStatus() == null || bid.getApprovalStatus().isBlank()) {
            bid.setApprovalStatus("PENDING_APPROVAL");
        }
        if (bid.getBidResult() == null || bid.getBidResult().isBlank()) {
            bid.setBidResult("PENDING");
        }
        return bidRepo.save(bid);
    }

    @Transactional
    public BidRecord approveBid(Long id, boolean approved, String comment) {
        BidRecord bid = bidRepo.findById(id).orElseThrow(() -> new BizException("投标记录不存在"));
        bid.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
        bid.setApproverName(AuthContext.getCurrentRealName());
        bid.setApprovalComment(comment);
        return bidRepo.save(bid);
    }

    @Transactional
    public BidRecord summarizeBid(Long id, String bidResult, String summary) {
        BidRecord bid = bidRepo.findById(id).orElseThrow(() -> new BizException("投标记录不存在"));
        bid.setBidResult(bidResult);
        bid.setResultSummary(summary);
        bid.setArchived(true);
        bidRepo.save(bid);

        // 需求规范 4.2.6：废标/未中标自动将机会改为已关闭；已中标待录合同关闭；流标保留机会
        if (bid.getOpportunityId() != null) {
            oppRepo.findById(bid.getOpportunityId()).ifPresent(opp -> {
                if ("LOST".equals(bidResult) || "INVALID".equals(bidResult)) {
                    opp.setStatus("CLOSED");
                    opp.setCloseReason("LOST".equals(bidResult) ? "投标未中标自动关闭" : "投标废标自动关闭");
                    opp.setUpdatedAt(LocalDateTime.now());
                    oppRepo.save(opp);
                } else if ("WON".equals(bidResult)) {
                    opp.setStatus("WON");
                    opp.setUpdatedAt(LocalDateTime.now());
                    oppRepo.save(opp);
                }
            });
        }
        return bid;
    }
}
