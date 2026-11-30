package br.com.alta.api.domain.employeetraining;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "employee_training")
public class EmployeeTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "training_id")
    private Long trainingId;

    @Column(name = "training_session_id")
    private Long trainingSessionId;

    @Column(name = "status")
    private String status;

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    @Column(name = "completion_date")
    private LocalDate completionDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;
}