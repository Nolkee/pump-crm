package edu.cju.pms.repository;

import edu.cju.pms.entity.service.EquipmentArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EquipmentArchiveRepository extends JpaRepository<EquipmentArchive, Long> {
    Optional<EquipmentArchive> findByEquipmentNo(String equipmentNo);
    List<EquipmentArchive> findByContractId(Long contractId);
    List<EquipmentArchive> findAllByOrderByIdDesc();
}
