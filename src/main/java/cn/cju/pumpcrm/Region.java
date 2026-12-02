package cn.cju.pumpcrm;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "sales_region", uniqueConstraints = {@UniqueConstraint(columnNames = {"code"}), @UniqueConstraint(columnNames = {"name"})})
public class Region extends RecordEntity {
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
    public Department department;
}
