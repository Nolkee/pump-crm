package edu.cju.pms.repository;

import edu.cju.pms.entity.price.PriceBookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PriceBookRepository extends JpaRepository<PriceBookItem, Long> {
    List<PriceBookItem> findByDepartmentOrderByIdDesc(String department);
    List<PriceBookItem> findByProductCategoryOrderByIdDesc(String productCategory);
    Optional<PriceBookItem> findByProductIdAndDepartment(Long productId, String department);
}
