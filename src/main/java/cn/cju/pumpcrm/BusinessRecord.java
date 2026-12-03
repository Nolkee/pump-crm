package cn.cju.pumpcrm;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

@Entity
@Table(name = "business_record", indexes = {
    @Index(columnList = "kind"), @Index(columnList = "parent_id"), @Index(columnList = "customer_id")
}, uniqueConstraints = @UniqueConstraint(columnNames = {"kind", "record_code"}))
class BusinessRecord extends RecordEntity {
    @Column(nullable = false, length = 36)
    public String kind;
    @Column(name = "record_code", length = 100)
    public String code;
    @Column(nullable = false, length = 32)
    public String state = "DRAFT";
    @Column(nullable = false)
    public LocalDate createdOn;
    @Column(name = "parent_id")
    public Long parentId;
    @Column(name = "customer_id")
    public Long customerId;
    @Column(name = "product_id")
    public Long productId;
    @Column(name = "owner_id", nullable = false)
    public Long ownerId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    private BusinessRecord parent;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", insertable = false, updatable = false)
    private Employee owner;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    public Map<String, Object> fields = new LinkedHashMap<>();

    public Long getIdForBusiness() { return id; }
}

@Entity
@Table(name = "business_file")
class BusinessFile extends RecordEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id")
    BusinessRecord record;
    @Column(nullable = false, length = 200)
    String filename;
    @Lob @Column(nullable = false)
    byte[] content;
}

interface BusinessRepository extends JpaRepository<BusinessRecord, Long> {
    List<BusinessRecord> findByKindOrderByIdDesc(String kind);
    List<BusinessRecord> findByParentIdOrderByIdAsc(Long id);
    List<BusinessRecord> findByCustomerIdOrderByIdDesc(Long customerId);
    boolean existsByKind(String kind);
}

interface BusinessFileRepository extends JpaRepository<BusinessFile, Long> {
    interface Info {
        Long getId();
        String getFilename();
    }
    List<Info> findByRecordIdOrderById(Long id);
}
