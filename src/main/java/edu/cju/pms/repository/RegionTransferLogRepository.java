package edu.cju.pms.repository;

import edu.cju.pms.entity.base.RegionTransferLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegionTransferLogRepository extends JpaRepository<RegionTransferLog, Long> {
    List<RegionTransferLog> findTop50ByOrderByTransferTimeDesc();
}
