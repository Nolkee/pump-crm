package cn.cju.pumpcrm;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "catalog_product", uniqueConstraints = {@UniqueConstraint(columnNames = {"model"})})
public class Product extends RecordEntity {
    @NotBlank
    @Size(max = 120)
    @Column(length = 120, nullable = false)
    public String name;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    public String model;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    public ProductCategory category;

    @Size(max = 1000)
    @Column(length = 1000)
    public String parameters;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2, nullable = false)
    public BigDecimal listPrice;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2, nullable = false)
    public BigDecimal weightKg;

    @NotNull
    @Min(0) @Max(3650)
    @Column(nullable = false)
    public Integer leadDays;

    @Size(max = 500)
    @Column(length = 500)
    public String sample;
}
