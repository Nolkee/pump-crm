package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import static cn.cju.pumpcrm.DomainTypes.*;

@Entity
@Table(name = "crm_contact")
public class Contact extends RecordEntity {
    @NotNull
    @Column(name = "customer_id", nullable = false)
    public Long customerId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;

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

    @Size(max = 80)
    @Column(length = 80)
    public String position;

    @Size(max = 40)
    @Column(length = 40)
    public String phone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    public ContactDuty duty;
}
