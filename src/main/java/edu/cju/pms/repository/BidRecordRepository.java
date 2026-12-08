package edu.cju.pms.repository;

import edu.cju.pms.entity.sales.BidRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRecordRepository extends JpaRepository<BidRecord, Long> {
    List<BidRecord> findAllByOrderByCreatedAtDesc();
    List<BidRecord> findByOpportunityId(Long opportunityId);
}
