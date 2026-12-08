package edu.cju.pms.repository;

import edu.cju.pms.entity.service.IotDeviceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IotDeviceConfigRepository extends JpaRepository<IotDeviceConfig, Long> {
    Optional<IotDeviceConfig> findByMeterId(String meterId);
    List<IotDeviceConfig> findByEquipmentNoOrderByIdAsc(String equipmentNo);
    List<IotDeviceConfig> findByAnalysisGroupOrderByIdAsc(String analysisGroup);
}
