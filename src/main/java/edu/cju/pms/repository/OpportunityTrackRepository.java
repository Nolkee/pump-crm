package edu.cju.pms.repository;

import edu.cju.pms.entity.sales.OpportunityTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OpportunityTrackRepository extends JpaRepository<OpportunityTrack, Long> {
    List<OpportunityTrack> findByOpportunityIdOrderByTrackTimeDesc(Long opportunityId);
}
