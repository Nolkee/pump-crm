package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "sales_employee", uniqueConstraints = {@UniqueConstraint(columnNames = {"code"})})
public class Employee extends RecordEntity {
    @NotBlank
    @Size(max = 24)
    @Column(length = 24, nullable = false)
    public String code;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    public String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    public Gender gender;

    @PastOrPresent
    public LocalDate birthday;

    @Size(max = 40)
    @Column(length = 40)
    public String phone;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    public String position;

    @NotNull
    @Column(name = "region_id", nullable = false)
    public Long regionId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_id", insertable = false, updatable = false)
    private Region region;
}
