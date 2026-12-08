package edu.cju.pms.repository;

import edu.cju.pms.entity.office.CompanyNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompanyNoticeRepository extends JpaRepository<CompanyNotice, Long> {
    List<CompanyNotice> findAllByOrderByPublishedAtDesc();
    List<CompanyNotice> findByCategoryOrderByPublishedAtDesc(String category);
}
