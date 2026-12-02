package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "weekly_report", uniqueConstraints = {@UniqueConstraint(columnNames = {"employee_id", "week_start"})})
public class WeeklyReport extends RecordEntity {
    @Column(name = "employee_id", nullable = false)
    public Long employeeId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", insertable = false, updatable = false)
    private Employee employee;

    @NotNull
    @Column(name = "week_start", nullable = false)
    public LocalDate weekStart;

    @NotBlank
    @Size(max = 2000)
    @Column(length = 2000, nullable = false)
    public String summary;

    @NotBlank
    @Size(max = 2000)
    @Column(length = 2000, nullable = false)
    public String nextPlan;
}
