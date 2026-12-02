package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "staff_itinerary", uniqueConstraints = {@UniqueConstraint(columnNames = {"employee_id", "work_date"})})
public class Itinerary extends RecordEntity {
    @Column(name = "employee_id", nullable = false)
    public Long employeeId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", insertable = false, updatable = false)
    private Employee employee;

    @NotNull
    @Column(name = "work_date", nullable = false)
    public LocalDate workDate;

    @NotBlank
    @Size(max = 120)
    @Column(length = 120, nullable = false)
    public String plannedPlace;

    @Size(max = 120)
    @Column(length = 120)
    public String actualPlace;

    @Size(max = 500)
    @Column(length = 500)
    public String note;
}
