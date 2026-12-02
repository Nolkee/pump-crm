package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "customer_reference")
public class CustomerReference extends RecordEntity {
    @NotNull
    @Column(name = "customer_id", nullable = false)
    public Long customerId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    public ReferenceKind kind;

    @NotBlank
    @Size(max = 150)
    @Column(length = 150, nullable = false)
    public String title;

    @Size(max = 80)
    @Column(length = 80)
    public String sourceNumber;

    @NotNull
    @Column(name = "recordDate", nullable = false)
    public LocalDate recordDate;

    @Size(max = 1000)
    @Column(length = 1000)
    public String note;
}
