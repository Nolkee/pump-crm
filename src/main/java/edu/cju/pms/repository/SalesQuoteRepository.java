package edu.cju.pms.repository;

import edu.cju.pms.entity.sales.SalesQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalesQuoteRepository extends JpaRepository<SalesQuote, Long> {
    List<SalesQuote> findAllByOrderByCreatedAtDesc();
    List<SalesQuote> findByOpportunityIdOrderByCreatedAtDesc(Long opportunityId);
}
