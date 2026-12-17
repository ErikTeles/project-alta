package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, UUID> {
    boolean existsByEmployeeId(UUID employeeId);
}
