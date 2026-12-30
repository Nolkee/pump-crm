package edu.cju.pms.repository;

import edu.cju.pms.entity.service.IotTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IotTelemetryRepository extends JpaRepository<IotTelemetry, Long> {
    List<IotTelemetry> findByDeviceConfigIdOrderByRecordedAtAsc(Long deviceConfigId);
    List<IotTelemetry> findByEquipmentNoOrderByRecordedAtAsc(String equipmentNo);
    List<IotTelemetry> findTop50ByIsAlarmTrueOrderByRecordedAtDesc();
    List<IotTelemetry> findTop50ByEquipmentNoAndIsAlarmTrueOrderByRecordedAtDesc(String equipmentNo);
    List<IotTelemetry> findTop200ByOrderByRecordedAtDesc();
}
