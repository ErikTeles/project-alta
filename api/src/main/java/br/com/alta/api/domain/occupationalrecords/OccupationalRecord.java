package br.com.alta.api.domain.occupationalrecords;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.requirement.Requirement;
import br.com.alta.api.domain.training.EmployeeTraining;
import br.com.alta.api.domain.training.Training;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "occupational_records")
public class OccupationalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotBlank
    @Column(name = "title", nullable = false)
    private String title;

    @NotNull
    @Column(name = "performed_at", nullable = false)
    private LocalDate performedAt;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "employee_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_occupational_record_employee")
    )
    private Employee employee;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false)
    private RecordType recordType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "training_id",
            foreignKey = @ForeignKey(name = "fk_occupational_record_training")
    )
    private Training training;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "employee_training_id",
            unique = true,
            foreignKey = @ForeignKey(name = "fk_occupational_record_employee_training")
    )
    private EmployeeTraining employeeTraining;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "requirement_id",
            foreignKey = @ForeignKey(name = "fk_occupational_record_requirement")
    )
    private Requirement requirement;
}