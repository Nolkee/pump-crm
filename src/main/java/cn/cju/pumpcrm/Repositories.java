package cn.cju.pumpcrm;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static cn.cju.pumpcrm.DomainTypes.Department;

interface RegionRepository extends JpaRepository<Region, Long> {}

interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByCode(String code);
}

interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByNameKeyAndIdNot(String nameKey, Long excludedId);
}

interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByCustomerIdOrderByIdDesc(Long customerId);
}

interface ReferenceRepository extends JpaRepository<CustomerReference, Long> {
    List<CustomerReference> findByCustomerIdOrderByRecordDateDesc(Long customerId);
}

interface ProductRepository extends JpaRepository<Product, Long> {}

interface AttachmentRepository extends JpaRepository<ProductAttachment, Long> {
    interface Metadata {
        Long getId();
        String getFilename();
    }

    List<Metadata> findByProductIdOrderByIdAsc(Long productId);
    Optional<ProductAttachment> findByProductIdAndId(Long productId, Long id);
}

interface PriceRepository extends JpaRepository<PriceEntry, Long> {
    List<PriceEntry> findByDepartmentOrderByIdDesc(Department department);
}

interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateAsc(Long employeeId, LocalDate from, LocalDate to);
}

interface WeeklyRepository extends JpaRepository<WeeklyReport, Long> {
    List<WeeklyReport> findByEmployeeIdOrderByWeekStartDesc(Long employeeId);
}
