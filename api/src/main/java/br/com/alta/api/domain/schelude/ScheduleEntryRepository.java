package br.com.alta.api.domain.schelude;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleEntryRepository extends JpaRepository<ScheduleEntry, UUID> {

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.user", "createdBy"})
    Optional<ScheduleEntry> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.user", "createdBy"})
    List<ScheduleEntry> findAll();

    @EntityGraph(attributePaths = {"employee", "employee.user", "createdBy"})
    List<ScheduleEntry> findAllByWeekStart(LocalDate weekStart);

    @EntityGraph(attributePaths = {"employee", "employee.user", "createdBy"})
    List<ScheduleEntry> findAllByEmployeeUserId(UUID employeeId);

    @EntityGraph(attributePaths = {"employee", "employee.user", "createdBy"})
    List<ScheduleEntry> findAllByWeekStartAndEmployeeUserId(LocalDate weekStart, UUID employeeId);

    boolean existsByEmployeeUserIdAndWorkDate(UUID employeeId, LocalDate workDate);
}
