package br.com.alta.api.domain.attendance;

import br.com.alta.api.domain.training.EmployeeTraining;
import br.com.alta.api.domain.training.EmployeeTrainingRepository;
import br.com.alta.api.domain.training.EmployeeTrainingStatus;
import br.com.alta.api.domain.training.TrainingStatus;
import br.com.alta.api.infra.exception.ConstraintException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final EmployeeTrainingRepository employeeTrainingRepository;

    @Transactional(readOnly = true)
    public AttendanceSummaryDTO summary(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ConstraintException("As datas inicial e final são obrigatórias.");
        }
        if (to.isBefore(from)) {
            throw new ConstraintException("A data final não pode ser anterior à data inicial.");
        }

        List<EmployeeTraining> current = employeeTrainingRepository.findAllForAttendancePeriod(
                from, to, TrainingStatus.EXECUTED);

        PeriodStats currentStats = stats(current);

        long periodDays = ChronoUnit.DAYS.between(from, to) + 1;
        LocalDate previousTo = from.minusDays(1);
        LocalDate previousFrom = previousTo.minusDays(periodDays - 1);
        List<EmployeeTraining> previous = employeeTrainingRepository.findAllForAttendancePeriod(
                previousFrom, previousTo, TrainingStatus.EXECUTED);
        PeriodStats previousStats = stats(previous);

        return new AttendanceSummaryDTO(
                currentStats.rate(),
                currentStats.present(),
                currentStats.absent(),
                currentStats.total(),
                previousStats.rate(),
                currentStats.byDepartment()
        );
    }

    private PeriodStats stats(List<EmployeeTraining> links) {
        long present = 0;
        long absent = 0;
        Map<UUID, DepartmentAccumulator> departments = new LinkedHashMap<>();

        for (EmployeeTraining link : links) {
            boolean isPresent = link.getStatus() == EmployeeTrainingStatus.COMPLETED;
            boolean isAbsent = link.getStatus() == EmployeeTrainingStatus.FAILED;

            if (!isPresent && !isAbsent) {
                continue;
            }

            if (isPresent) {
                present++;
            } else {
                absent++;
            }

            UUID departmentId = link.getEmployee().getDepartment().getId();
            String departmentName = link.getEmployee().getDepartment().getName();
            DepartmentAccumulator accumulator = departments.computeIfAbsent(
                    departmentId,
                    id -> new DepartmentAccumulator(id, departmentName)
            );

            if (isPresent) {
                accumulator.present++;
            } else {
                accumulator.absent++;
            }
        }

        List<AttendanceSummaryDTO.DepartmentAttendanceDTO> byDepartment = departments.values().stream()
                .map(accumulator -> new AttendanceSummaryDTO.DepartmentAttendanceDTO(
                        accumulator.departmentId,
                        accumulator.departmentName,
                        percentage(accumulator.present, accumulator.absent),
                        accumulator.present,
                        accumulator.absent,
                        accumulator.present + accumulator.absent
                ))
                .sorted(Comparator
                        .comparing(
                                AttendanceSummaryDTO.DepartmentAttendanceDTO::rate,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(
                                AttendanceSummaryDTO.DepartmentAttendanceDTO::departmentName,
                                String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new PeriodStats(
                present,
                absent,
                present + absent,
                percentage(present, absent),
                byDepartment
        );
    }

    private Integer percentage(long present, long absent) {
        long total = present + absent;
        if (total == 0) {
            return null;
        }
        return (int) Math.round((present * 100.0) / total);
    }

    private record PeriodStats(
            long present,
            long absent,
            long total,
            Integer rate,
            List<AttendanceSummaryDTO.DepartmentAttendanceDTO> byDepartment
    ) {
    }

    private static final class DepartmentAccumulator {
        private final UUID departmentId;
        private final String departmentName;
        private long present;
        private long absent;

        private DepartmentAccumulator(UUID departmentId, String departmentName) {
            this.departmentId = departmentId;
            this.departmentName = departmentName;
        }
    }
}
