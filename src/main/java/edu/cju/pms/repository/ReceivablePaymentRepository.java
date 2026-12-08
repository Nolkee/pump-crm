package edu.cju.pms.repository;

import edu.cju.pms.entity.receivable.ReceivablePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReceivablePaymentRepository extends JpaRepository<ReceivablePayment, Long> {
    List<ReceivablePayment> findByContractIdOrderByPaymentDateDesc(Long contractId);
    List<ReceivablePayment> findAllByOrderByPaymentDateDesc();
}
