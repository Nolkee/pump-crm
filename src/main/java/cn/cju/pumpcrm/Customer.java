package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.util.Locale;

@Entity
@Table(name = "crm_customer", uniqueConstraints = {@UniqueConstraint(columnNames = {"name_key"})})
public class Customer extends RecordEntity {
    @NotBlank
    @Size(max = 150)
    @Column(length = 150, nullable = false)
    public String name;

    @JsonIgnore
    @Column(name = "name_key", length = 450, nullable = false)
    private String nameKey;

    @PrePersist @PreUpdate
    private void normalizeName() {
        nameKey = name.strip().toUpperCase(Locale.ROOT);
    }

    @NotNull
    @Column(name = "region_id", nullable = false)
    public Long regionId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_id", insertable = false, updatable = false)
    private Region region;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    public String industry;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    public String buyerType;

    @Size(max = 250)
    @Column(length = 250)
    public String address;

    @Size(max = 40)
    @Column(length = 40)
    public String phone;

    @Size(max = 250)
    @Column(length = 250)
    public String billingAddress;

    @Size(max = 40)
    @Column(length = 40)
    public String billingPhone;
}
