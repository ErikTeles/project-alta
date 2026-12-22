package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, UUID> {

    @Query("""
            select et from EmployeeTraining et
            join fetch et.trainingSession ts
            join fetch ts.training t
            join fetch et.employee e
            where et.status = :status
              and et.completionDate is not null
            """)
    List<EmployeeTraining> findAllByStatusWithDetails(@Param("status") EmployeeTrainingStatus status);
    boolean existsByEmployeeId(UUID employeeId);

    @EntityGraph(attributePaths = {"employee.user", "employee.department", "trainingSession"})
    List<EmployeeTraining> findAllByTrainingSessionId(UUID trainingSessionId);

    @EntityGraph(attributePaths = {"employee.user", "employee.department", "trainingSession"})
    @Query("select et from EmployeeTraining et where et.trainingSession.id in :sessionIds")
    List<EmployeeTraining> findAllByTrainingSessionIdIn(@Param("sessionIds") Collection<UUID> sessionIds);

    @EntityGraph(attributePaths = {"employee.department", "trainingSession"})
    @Query("""
            select et from EmployeeTraining et
            where et.trainingSession.date >= :start
              and et.trainingSession.date <= :end
              and et.trainingSession.status = :status
            """)
    List<EmployeeTraining> findAllForAttendancePeriod(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("status") TrainingStatus status
    );

    /**
     * Treinamentos de todos os registros de vínculo do usuário, para que a troca de cargo
     * (que cria um novo registro em employees) não faça o colaborador "perder" certificados.
     */
    @EntityGraph(attributePaths = {"employee.user", "employee.department", "trainingSession", "trainingSession.training"})
    @Query("select et from EmployeeTraining et where et.employee.user.id in :userIds")
    List<EmployeeTraining> findAllByUserIds(@Param("userIds") Collection<UUID> userIds);
}
