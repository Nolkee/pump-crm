package edu.cju.pms.repository;

import edu.cju.pms.entity.receivable.ReceivablePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ReceivablePaymentRepository extends JpaRepository<ReceivablePayment, Long> {
    List<ReceivablePayment> findByContractIdOrderByPaymentDateDesc(Long contractId);
    List<ReceivablePayment> findAllByOrderByPaymentDateDesc();

    @Query("select coalesce(sum(p.amount), 0) from ReceivablePayment p where p.contractId = :contractId")
    BigDecimal sumAmountByContractId(@Param("contractId") Long contractId);

    @Query("select coalesce(sum(p.amount), 0) from ReceivablePayment p")
    BigDecimal sumAllAmount();
}
