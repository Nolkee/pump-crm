package edu.cju.pms.repository;

import edu.cju.pms.entity.service.ServiceTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceTicketRepository extends JpaRepository<ServiceTicket, Long> {
    List<ServiceTicket> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<ServiceTicket> findAllByOrderByCreatedAtDesc();
}
