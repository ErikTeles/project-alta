package br.com.alta.api.domain.employee;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    @Override
    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    Optional<Employee> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAll();

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAllByActive(boolean active);

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAllByUserId(UUID userId);

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAllByDepartmentId(UUID departmentId);

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAllByJobPositionId(UUID jobPositionId);

    Optional<Employee> findByUserIdAndActiveTrue(UUID userId);

    boolean existsByDepartmentId(UUID departmentId);
    boolean existsByJobPositionId(UUID jobPositionId);
    boolean existsByUserIdAndActiveTrue(UUID userId);
    boolean existsByUserId(UUID userId);
}
