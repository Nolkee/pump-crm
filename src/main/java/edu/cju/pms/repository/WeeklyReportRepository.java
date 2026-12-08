package edu.cju.pms.repository;

import edu.cju.pms.entity.office.WeeklyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WeeklyReportRepository extends JpaRepository<WeeklyReport, Long> {
    List<WeeklyReport> findAllByOrderByCreatedAtDesc();
    List<WeeklyReport> findByUserIdOrderByCreatedAtDesc(Long userId);
}
