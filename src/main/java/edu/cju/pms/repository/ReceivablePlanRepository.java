package edu.cju.pms.repository;

import edu.cju.pms.entity.receivable.ReceivablePlan;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReceivablePlanRepository extends JpaRepository<ReceivablePlan, Long> {
    List<ReceivablePlan> findByContractIdOrderByDueDateAsc(Long contractId);
    List<ReceivablePlan> findAllByOrderByDueDateAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ReceivablePlan p where p.contractId = :contractId order by p.dueDate asc, p.id asc")
    List<ReceivablePlan> findByContractIdForUpdate(@Param("contractId") Long contractId);
}
