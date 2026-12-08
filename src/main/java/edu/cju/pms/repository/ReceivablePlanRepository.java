package edu.cju.pms.repository;

import edu.cju.pms.entity.receivable.ReceivablePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReceivablePlanRepository extends JpaRepository<ReceivablePlan, Long> {
    List<ReceivablePlan> findByContractIdOrderByDueDateAsc(Long contractId);
    List<ReceivablePlan> findAllByOrderByDueDateAsc();
}
