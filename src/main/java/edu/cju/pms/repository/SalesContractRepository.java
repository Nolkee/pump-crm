package edu.cju.pms.repository;

import edu.cju.pms.entity.contract.SalesContract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SalesContractRepository extends JpaRepository<SalesContract, Long> {
    Optional<SalesContract> findByContractCode(String contractCode);
    List<SalesContract> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<SalesContract> findAllByOrderByCreatedAtDesc();
}
