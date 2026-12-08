package edu.cju.pms.repository;

import edu.cju.pms.entity.sales.SalesOpportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalesOpportunityRepository extends JpaRepository<SalesOpportunity, Long> {
    List<SalesOpportunity> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<SalesOpportunity> findAllByOrderByCreatedAtDesc();
    List<SalesOpportunity> findByStatusOrderByCreatedAtDesc(String status);
}
