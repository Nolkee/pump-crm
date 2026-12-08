package edu.cju.pms.repository;

import edu.cju.pms.entity.service.ReturnPumpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReturnPumpRecordRepository extends JpaRepository<ReturnPumpRecord, Long> {
    List<ReturnPumpRecord> findByContractCodeContainingIgnoreCase(String contractCode);
    List<ReturnPumpRecord> findAllByOrderByIdDesc();
}
