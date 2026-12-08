package edu.cju.pms.repository;

import edu.cju.pms.entity.service.ServiceTrackLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceTrackLogRepository extends JpaRepository<ServiceTrackLog, Long> {
    List<ServiceTrackLog> findByTicketIdOrderByLogTimeDesc(Long ticketId);
}
