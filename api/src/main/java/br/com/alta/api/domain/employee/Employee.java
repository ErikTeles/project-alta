package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.user.User;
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
@Table(name = "employees")public class Employee {
  
   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   @Column(name = "id")
   private UUID id;

   @OneToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(
           name = "user_id",
           nullable = false,
           unique = true,
           foreignKey = @ForeignKey(name = "fkEmployeeUser")
   )
   private User user;

//   private UUID userId;

   @Column(name = "admission_date", nullable = false)
   private LocalDate admissionDate;

   @Column (name = "termination_date")
   private LocalDate terminationDate;

   // Não teria que criar uma relacional FK como user_id?
   @Column(name = "department_id", nullable = false)
   private UUID departmentId;

   @Column(name = "active", nullable = false)
   private boolean active;

   @Column(name = "job_position_id", nullable = false)
   private UUID jobPositionId;


}
