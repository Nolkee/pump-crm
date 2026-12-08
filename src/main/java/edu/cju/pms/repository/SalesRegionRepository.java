package edu.cju.pms.repository;

import edu.cju.pms.entity.base.SalesRegion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SalesRegionRepository extends JpaRepository<SalesRegion, Long> {
    Optional<SalesRegion> findByRegionCode(String regionCode);
    Optional<SalesRegion> findByRegionName(String regionName);
}
