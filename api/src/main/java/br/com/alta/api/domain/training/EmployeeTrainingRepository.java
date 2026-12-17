package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
