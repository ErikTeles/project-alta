package br.com.alta.api.domain.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    boolean existsByDepartmentId(UUID departmentId);
    boolean existsByJobPositionId(UUID jobPositionId);

    @Query("""
            select e from Employee e
            join fetch e.user u
            join fetch e.jobPosition jp
            join fetch e.department d
            where e.active = true
            """)
    List<Employee> findAllActiveWithDetails();
}
