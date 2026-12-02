package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "department_price", uniqueConstraints = {@UniqueConstraint(columnNames = {"product_id", "department"})})
public class PriceEntry extends RecordEntity {
    @NotNull
    @Column(name = "product_id", nullable = false)
    public Long productId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    public Department department;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2, nullable = false)
    public BigDecimal unitPrice;

    @Size(max = 500)
    @Column(length = 500)
    public String note;
}
