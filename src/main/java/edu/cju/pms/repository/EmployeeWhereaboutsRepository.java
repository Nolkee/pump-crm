package edu.cju.pms.repository;

import edu.cju.pms.entity.office.EmployeeWhereabouts;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeWhereaboutsRepository extends JpaRepository<EmployeeWhereabouts, Long> {
    List<EmployeeWhereabouts> findAllByOrderByPlanDateDescUpdatedAtDesc();
}
