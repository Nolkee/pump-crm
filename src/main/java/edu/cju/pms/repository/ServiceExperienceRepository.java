package edu.cju.pms.repository;

import edu.cju.pms.entity.service.ServiceExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceExperienceRepository extends JpaRepository<ServiceExperience, Long> {
    List<ServiceExperience> findAllByOrderByCreatedAtDesc();
}
