package br.com.alta.api.domain.training;

import br.com.alta.api.domain.employee.Employee;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "employee_trainings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_employee_training_session",
                columnNames = {"employee_id", "training_session_id"}
        )
)
public class EmployeeTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "employee_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_employee_training_employee")
    )
    private Employee employee;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "training_session_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_employee_training_training_session")
    )
    private TrainingSession trainingSession;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private EmployeeTrainingStatus status;

    @Column(name = "enrollment_date")
    private LocalDateTime enrollmentDate;

    @Column(name = "completion_date")
    private LocalDateTime completionDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;
}