package edu.cju.pms.repository;

import edu.cju.pms.entity.service.MaintenancePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MaintenancePlanRepository extends JpaRepository<MaintenancePlan, Long> {
    List<MaintenancePlan> findByPlanScopeOrderByNextDueDateAsc(String planScope);
    Optional<MaintenancePlan> findByPlanScopeAndTargetKey(String planScope, String targetKey);
    List<MaintenancePlan> findAllByOrderByNextDueDateAsc();
}
