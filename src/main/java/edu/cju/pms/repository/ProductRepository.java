package edu.cju.pms.repository;

import edu.cju.pms.entity.base.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByModelCode(String modelCode);
    List<Product> findByCategoryOrderByIdDesc(String category);
    List<Product> findByIsStagnantTrueOrderByIdDesc();
    List<Product> findByIsStagnantTrueAndClearanceStatusOrderByIdDesc(String clearanceStatus);
    List<Product> findByCategoryAndIsStagnantTrueAndClearanceStatusOrderByIdDesc(String category, String clearanceStatus);
}
