package edu.cju.pms.repository;

import edu.cju.pms.entity.base.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCustomerName(String customerName);
    boolean existsByCustomerName(String customerName);
    List<Customer> findByCustomerNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(String name, String industry);
}
