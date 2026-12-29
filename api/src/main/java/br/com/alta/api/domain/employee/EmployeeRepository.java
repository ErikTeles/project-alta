package br.com.alta.api.domain.employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    @Override
    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    Optional<Employee> findById(UUID id);

    @EntityGraph(attributePaths = {"user"})
    @Query("select e from Employee e where e.id in :ids")
    List<Employee> findAllByIdWithUser(@Param("ids") Collection<UUID> ids);

    @Override
    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAll();

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    List<Employee> findAllByActive(boolean active);

    @EntityGraph(attributePaths = {
            "user",
            "department",
            "jobPosition",
            "jobPosition.requirements",
            "jobPosition.requirements.requirement"
    })
    @Query("select distinct e from Employee e where e.active = true")
    List<Employee> findAllActiveForExpirations();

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

    long countByActiveTrue();

    @Query("select count(distinct e.department.id) from Employee e where e.active = true")
    long countDistinctDepartmentsByActiveTrue();

    @EntityGraph(attributePaths = {"user", "department", "jobPosition"})
    @Query("""
            select e from Employee e
            where (:active is null or e.active = :active)
              and (:departmentId is null or e.department.id = :departmentId)
              and (:userId is null or e.user.id = :userId)
              and (:jobPositionId is null or e.jobPosition.id = :jobPositionId)
              and (
                    :namePattern is null
                    or lower(e.user.name) like :namePattern
                    or (:cpfPattern is not null and e.user.cpf like :cpfPattern)
              )
            """)
    Page<Employee> search(
            @Param("active") Boolean active,
            @Param("departmentId") UUID departmentId,
            @Param("userId") UUID userId,
            @Param("jobPositionId") UUID jobPositionId,
            @Param("namePattern") String namePattern,
            @Param("cpfPattern") String cpfPattern,
            Pageable pageable
    );
}
