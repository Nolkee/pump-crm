package edu.cju.pms.repository;

import edu.cju.pms.entity.base.CustomerContact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerContactRepository extends JpaRepository<CustomerContact, Long> {
    List<CustomerContact> findByCustomerIdOrderByIdDesc(Long customerId);
}
