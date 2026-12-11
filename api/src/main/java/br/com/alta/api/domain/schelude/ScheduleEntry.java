package br.com.alta.api.domain.schelude;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "schedule_entries",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_schedule_entry_employee_date",
                columnNames = {"employee_id", "work_date"}
        ),
        indexes = @Index(
                name = "idx_schedule_entry_week_employee",
                columnList = "week_start, employee_id"
        )
)
public class ScheduleEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "employee_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_schedule_entry_employee")
    )
    private Employee employee;

    @NotNull
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    // Segunda-feira da semana de work_date; preenchido automaticamente
    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false)
    private ScheduleEntryType entryType;

    // Obrigatório quando entryType = WORK; nulo nos demais casos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "shift_id",
            foreignKey = @ForeignKey(name = "fk_schedule_entry_shift")
    )
    private Shift shift;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ScheduleStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "created_by",
            foreignKey = @ForeignKey(name = "fk_schedule_entry_created_by")
    )
    private User createdBy;

    @AssertTrue(message = "O turno é obrigatório para dias de trabalho e deve ser vazio nos demais casos")
    private boolean isShiftConsistentWithType() {
        return (entryType == ScheduleEntryType.WORK) == (shift != null);
    }

    @PrePersist
    @PreUpdate
    private void fillWeekStart() {
        if (workDate != null) {
            this.weekStart = workDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
    }

    public void reassign(ScheduleEntryType entryType, Shift shift) {
        this.entryType = entryType;
        this.shift = shift;
    }

    public void publish() {
        this.status = ScheduleStatus.PUBLISHED;
    }
}
