package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, UUID> {
    boolean existsByEmployeeId(UUID employeeId);

    @EntityGraph(attributePaths = {"employee.user", "trainingSession"})
    List<EmployeeTraining> findAllByTrainingSessionId(UUID trainingSessionId);

    @EntityGraph(attributePaths = {"employee.user", "trainingSession"})
    @Query("select et from EmployeeTraining et where et.trainingSession.id in :sessionIds")
    List<EmployeeTraining> findAllByTrainingSessionIdIn(@Param("sessionIds") Collection<UUID> sessionIds);

    /**
     * Treinamentos de todos os registros de vínculo do usuário, para que a troca de cargo
     * (que cria um novo registro em employees) não faça o colaborador "perder" certificados.
     */
    @EntityGraph(attributePaths = {"employee.user", "trainingSession", "trainingSession.training"})
    @Query("select et from EmployeeTraining et where et.employee.user.id in :userIds")
    List<EmployeeTraining> findAllByUserIds(@Param("userIds") Collection<UUID> userIds);
}
