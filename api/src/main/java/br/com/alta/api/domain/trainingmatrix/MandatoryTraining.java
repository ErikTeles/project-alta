package br.com.alta.api.domain.trainingmatrix;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.training.Training;
import br.com.alta.api.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Regra de obrigatoriedade definida pelo RH: relaciona um treinamento a um
 * público (todos, departamento e/ou cargo) e configura validade e reciclagem.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "mandatory_trainings")
public class MandatoryTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "training_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_mandatory_training_training")
    )
    private Training training;

    @Column(name = "objective", length = 2000)
    private String objective;

    @Column(name = "audience", length = 500)
    private String audience;

    @Column(name = "unit", length = 120)
    private String unit;

    @Column(name = "area", length = 120)
    private String area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_mandatory_training_department"))
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_position_id", foreignKey = @ForeignKey(name = "fk_mandatory_training_job_position"))
    private JobPosition jobPosition;

    @Column(name = "applies_to_all", nullable = false)
    private boolean appliesToAll;

    @Column(name = "validity_months")
    private Integer validityMonths;

    @Column(name = "recycling_months")
    private Integer recyclingMonths;

    @Column(name = "min_workload_hours")
    private Integer minWorkloadHours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "responsible_user_id",
            foreignKey = @ForeignKey(name = "fk_mandatory_training_responsible")
    )
    private User responsible;

    @Column(name = "alert_days_before", nullable = false)
    private int alertDaysBefore;

    @Column(name = "active", nullable = false)
    private boolean active;
}
