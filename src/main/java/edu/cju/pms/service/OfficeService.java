package edu.cju.pms.service;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.entity.office.CompanyNotice;
import edu.cju.pms.entity.office.EmployeeWhereabouts;
import edu.cju.pms.entity.office.WeeklyReport;
import edu.cju.pms.repository.CompanyNoticeRepository;
import edu.cju.pms.repository.EmployeeWhereaboutsRepository;
import edu.cju.pms.repository.WeeklyReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OfficeService {
    private final CompanyNoticeRepository noticeRepo;
    private final EmployeeWhereaboutsRepository whereaboutsRepo;
    private final WeeklyReportRepository reportRepo;

    public OfficeService(CompanyNoticeRepository noticeRepo,
                         EmployeeWhereaboutsRepository whereaboutsRepo,
                         WeeklyReportRepository reportRepo) {
        this.noticeRepo = noticeRepo;
        this.whereaboutsRepo = whereaboutsRepo;
        this.reportRepo = reportRepo;
    }

    // ---- 4.7 公司信息发布与查询 ----
    public List<CompanyNotice> listNotices(String category, String keyword) {
        List<CompanyNotice> list = (category != null && !category.isBlank())
                ? noticeRepo.findByCategoryOrderByPublishedAtDesc(category)
                : noticeRepo.findAllByOrderByPublishedAtDesc();
        if (keyword == null || keyword.isBlank()) return list;
        String kw = keyword.toLowerCase();
        return list.stream().filter(n ->
                (n.getTitle() != null && n.getTitle().toLowerCase().contains(kw)) ||
                (n.getSummary() != null && n.getSummary().toLowerCase().contains(kw))
        ).toList();
    }

    public CompanyNotice saveNotice(CompanyNotice n) {
        if (n.getTitle() == null || n.getTitle().isBlank()) throw new BizException("公告标题不能为空");
        if (n.getPublisherName() == null || n.getPublisherName().isBlank()) {
            n.setPublisherName(AuthContext.getCurrentRealName());
        }
        if (n.getPublishDept() == null || n.getPublishDept().isBlank()) n.setPublishDept("市场部内勤");
        if (n.getPublishedAt() == null) n.setPublishedAt(LocalDateTime.now());
        return noticeRepo.save(n);
    }

    @Transactional
    public CompanyNotice viewNotice(Long id) {
        CompanyNotice n = noticeRepo.findById(id).orElseThrow(() -> new BizException("信息不存在"));
        n.setViewCount((n.getViewCount() == null ? 0 : n.getViewCount()) + 1);
        return noticeRepo.save(n);
    }

    public void deleteNotice(Long id) {
        noticeRepo.deleteById(id);
    }

    // ---- 4.8.1 去向管理 ----
    public List<EmployeeWhereabouts> listWhereabouts() {
        return whereaboutsRepo.findAllByOrderByPlanDateDescUpdatedAtDesc();
    }

    public EmployeeWhereabouts saveWhereabouts(EmployeeWhereabouts w) {
        if (w.getUserId() == null) w.setUserId(AuthContext.getCurrentUserId());
        if (w.getUserName() == null || w.getUserName().isBlank()) w.setUserName(AuthContext.getCurrentRealName());
        if (w.getPlanDate() == null) w.setPlanDate(LocalDate.now());
        w.setUpdatedAt(LocalDateTime.now());
        return whereaboutsRepo.save(w);
    }

    // ---- 4.8.2 周报管理 ----
    public List<WeeklyReport> listWeeklyReports(boolean mineOnly) {
        if (mineOnly) {
            return reportRepo.findByUserIdOrderByCreatedAtDesc(AuthContext.getCurrentUserId());
        }
        return reportRepo.findAllByOrderByCreatedAtDesc();
    }

    public WeeklyReport saveWeeklyReport(WeeklyReport r) {
        if (r.getUserId() == null) r.setUserId(AuthContext.getCurrentUserId());
        if (r.getUserName() == null || r.getUserName().isBlank()) r.setUserName(AuthContext.getCurrentRealName());
        if (r.getStatus() == null || r.getStatus().isBlank()) r.setStatus("SUBMITTED");
        return reportRepo.save(r);
    }

    @Transactional
    public WeeklyReport reviewWeeklyReport(Long id, String leaderComment) {
        SysUser current = AuthContext.get();
        if (current == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        if (!"ADMIN".equalsIgnoreCase(current.getRole())) {
            throw new BizException(403, "仅管理员账号可以进行领导批阅");
        }
        WeeklyReport r = reportRepo.findById(id).orElseThrow(() -> new BizException("周报不存在"));
        r.setLeaderComment(leaderComment);
        r.setReviewedBy(current.getRealName());
        r.setReviewedAt(LocalDateTime.now());
        r.setStatus("REVIEWED");
        return reportRepo.save(r);
    }
}
