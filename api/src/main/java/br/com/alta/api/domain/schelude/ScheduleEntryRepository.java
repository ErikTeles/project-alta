package br.com.alta.api.domain.schelude;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleEntryRepository extends JpaRepository<ScheduleEntry, UUID> {

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.user", "shift", "createdBy"})
    Optional<ScheduleEntry> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.user", "shift", "createdBy"})
    List<ScheduleEntry> findAll();

    @EntityGraph(attributePaths = {"employee", "employee.user", "shift", "createdBy"})
    List<ScheduleEntry> findAllByWeekStart(LocalDate weekStart);

    @EntityGraph(attributePaths = {"employee", "employee.user", "shift", "createdBy"})
    List<ScheduleEntry> findAllByEmployeeId(UUID employeeId);

    @EntityGraph(attributePaths = {"employee", "employee.user", "shift", "createdBy"})
    List<ScheduleEntry> findAllByWeekStartAndEmployeeId(LocalDate weekStart, UUID employeeId);

    boolean existsByEmployeeIdAndWorkDate(UUID employeeId, LocalDate workDate);

    boolean existsByEmployeeId(UUID employeeId);

    boolean existsByShiftId(UUID shiftId);
}
