package edu.cju.pms.repository;

import edu.cju.pms.entity.sales.CustomerVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerVisitRepository extends JpaRepository<CustomerVisit, Long> {
    List<CustomerVisit> findByCustomerIdOrderByVisitDateDesc(Long customerId);
    List<CustomerVisit> findAllByOrderByVisitDateDesc();
}
