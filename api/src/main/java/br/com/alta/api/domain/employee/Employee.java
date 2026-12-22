package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.user.User;
import jakarta.persistence.*;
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
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_employee_user")
    )
    private User user;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "job_position_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_employee_job_position")
    )
    private JobPosition jobPosition;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(
           name = "department_id",
           nullable = false,
           foreignKey = @ForeignKey(name = "fk_employee_department")
   )
    private Department department;
}
