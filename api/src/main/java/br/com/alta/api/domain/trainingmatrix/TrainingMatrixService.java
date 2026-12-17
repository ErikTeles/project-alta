package br.com.alta.api.domain.trainingmatrix;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecord;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.training.EmployeeTraining;
import br.com.alta.api.domain.training.EmployeeTrainingRepository;
import br.com.alta.api.domain.training.EmployeeTrainingStatus;
import br.com.alta.api.domain.training.Training;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Calcula a matriz de treinamentos obrigatórios por colaborador.
 * Somente leitura: nunca altera EmployeeTraining nem OccupationalRecord,
 * preservando o histórico existente.
 */
@Service
@RequiredArgsConstructor
public class TrainingMatrixService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MandatoryTrainingRepository mandatoryTrainingRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    @Transactional(readOnly = true)
    public List<TrainingMatrixEntryDTO> findMatrix(TrainingMatrixFilter filter) {
        return buildData(filter).rows().stream().map(this::toEntryDTO).toList();
    }

    @Transactional(readOnly = true)
    public TrainingMatrixDashboardDTO dashboard(TrainingMatrixFilter filter) {
        MatrixData data = buildData(filter);

        List<MatrixRow> applicable = data.rows().stream()
                .filter(row -> row.status() != TrainingMatrixStatus.NAO_APLICAVEL)
                .toList();

        long pendingEmployees = applicable.stream()
                .filter(row -> row.status() == TrainingMatrixStatus.PENDENTE)
                .map(row -> row.employee().getUserId())
                .distinct()
                .count();

        long expired = applicable.stream()
                .filter(row -> row.status() == TrainingMatrixStatus.VENCIDO)
                .count();

        long expiringSoon = applicable.stream()
                .filter(row -> row.status() == TrainingMatrixStatus.PROXIMO_VENCIMENTO)
                .count();

        Map<UUID, List<MatrixRow>> byEmployee = applicable.stream()
                .collect(Collectors.groupingBy(row -> row.employee().getUserId()));

        long withRequirements = byEmployee.size();
        long compliant = byEmployee.values().stream()
                .filter(rows -> rows.stream().allMatch(row -> row.status() == TrainingMatrixStatus.EM_DIA))
                .count();

        double percentage = withRequirements == 0
                ? 0d
                : Math.round((compliant * 1000d) / withRequirements) / 10d;

        long activeEmployees = data.rows().stream()
                .map(row -> row.employee().getUserId())
                .distinct()
                .count();

        return new TrainingMatrixDashboardDTO(
                data.activeRules(),
                activeEmployees,
                pendingEmployees,
                expired,
                expiringSoon,
                withRequirements,
                compliant,
                percentage
        );
    }

    @Transactional(readOnly = true)
    public List<TrainingMatrixAlertDTO> findAlerts(TrainingMatrixFilter filter) {
        return buildData(filter).rows().stream()
                .filter(row -> row.status() == TrainingMatrixStatus.VENCIDO
                        || row.status() == TrainingMatrixStatus.PROXIMO_VENCIMENTO
                        || row.status() == TrainingMatrixStatus.PENDENTE)
                .sorted(Comparator
                        .comparingInt((MatrixRow row) -> severity(row.status()))
                        .thenComparing(row -> row.expiration() == null ? LocalDate.MAX : row.expiration()))
                .limit(50)
                .map(this::toAlertDTO)
                .toList();
    }

    private MatrixData buildData(TrainingMatrixFilter filter) {
        List<MandatoryTraining> rules = mandatoryTrainingRepository.findAllActiveWithDetails();
        List<Employee> employees = employeeRepository.findAllActiveWithDetails();
        Map<UUID, List<CompletionRecord>> completions = loadCompletions(employees);

        LocalDate today = LocalDate.now();
        List<MatrixRow> rows = new ArrayList<>();

        for (Employee employee : employees) {
            for (MandatoryTraining rule : rules) {
                boolean applicable = isApplicable(rule, employee);
                CompletionRecord last = applicable
                        ? lastCompletion(completions.get(employee.getUserId()), rule)
                        : null;

                LocalDate completionDate = last == null ? null : last.date();
                LocalDate expiration = TrainingMatrixStatusCalculator.expirationDate(
                        completionDate, rule.getValidityMonths());
                LocalDate recycling = TrainingMatrixStatusCalculator.nextRecyclingDate(
                        completionDate, rule.getRecyclingMonths());

                TrainingMatrixStatus status = applicable
                        ? TrainingMatrixStatusCalculator.calculate(
                                completionDate, expiration, today, rule.getAlertDaysBefore())
                        : TrainingMatrixStatus.NAO_APLICAVEL;

                MatrixRow row = new MatrixRow(employee, rule, last, expiration, recycling, status);
                if (matchesFilter(row, filter)) {
                    rows.add(row);
                }
            }
        }

        return new MatrixData(rows, rules.size());
    }

    private Map<UUID, List<CompletionRecord>> loadCompletions(List<Employee> employees) {
        Set<UUID> employeeIds = employees.stream().map(Employee::getUserId).collect(Collectors.toSet());
        Map<UUID, List<CompletionRecord>> completions = new HashMap<>();

        List<EmployeeTraining> internalTrainings =
                employeeTrainingRepository.findAllByStatusWithDetails(EmployeeTrainingStatus.COMPLETED);

        for (EmployeeTraining employeeTraining : internalTrainings) {
            UUID employeeId = employeeTraining.getEmployee().getUserId();
            if (!employeeIds.contains(employeeId) || employeeTraining.getCompletionDate() == null) {
                continue;
            }
            Training training = employeeTraining.getTrainingSession().getTraining();
            completions.computeIfAbsent(employeeId, key -> new ArrayList<>())
                    .add(new CompletionRecord(
                            employeeTraining.getCompletionDate().toLocalDate(),
                            training.getId(),
                            null,
                            null,
                            "INTERNO"));
        }

        for (OccupationalRecord record : occupationalRecordRepository.findAllWithDetails()) {
            UUID employeeId = record.getEmployee().getUserId();
            if (!employeeIds.contains(employeeId)) {
                continue;
            }
            completions.computeIfAbsent(employeeId, key -> new ArrayList<>())
                    .add(new CompletionRecord(
                            record.getPerformedAt(),
                            null,
                            record.getRecordType().getId(),
                            record.getTitle(),
                            "EXTERNO"));
        }

        return completions;
    }

    private CompletionRecord lastCompletion(List<CompletionRecord> records, MandatoryTraining rule) {
        if (records == null || records.isEmpty()) {
            return null;
        }

        UUID trainingId = rule.getTraining().getId();
        UUID recordTypeId = rule.getTraining().getRecordType() == null
                ? null
                : rule.getTraining().getRecordType().getId();
        String trainingName = rule.getTraining().getName();

        return records.stream()
                .filter(record -> matchesCompletion(record, trainingId, recordTypeId, trainingName))
                .max(Comparator.comparing(CompletionRecord::date))
                .orElse(null);
    }

    private boolean matchesCompletion(
            CompletionRecord record,
            UUID trainingId,
            UUID recordTypeId,
            String trainingName
    ) {
        if (record.trainingId() != null) {
            return record.trainingId().equals(trainingId);
        }
        if (recordTypeId != null && recordTypeId.equals(record.recordTypeId())) {
            return true;
        }
        return record.title() != null
                && trainingName != null
                && record.title().equalsIgnoreCase(trainingName);
    }

    private boolean isApplicable(MandatoryTraining rule, Employee employee) {
        if (rule.isAppliesToAll()) {
            return true;
        }

        boolean hasTarget = rule.getDepartment() != null || rule.getJobPosition() != null;
        if (!hasTarget) {
            return false;
        }

        if (rule.getDepartment() != null
                && !rule.getDepartment().getId().equals(employee.getDepartment().getId())) {
            return false;
        }

        return rule.getJobPosition() == null
                || rule.getJobPosition().getId().equals(employee.getJobPosition().getId());
    }

    private boolean matchesFilter(MatrixRow row, TrainingMatrixFilter filter) {
        if (filter == null) {
            return true;
        }

        if (filter.departmentId() != null
                && !filter.departmentId().equals(row.employee().getDepartment().getId())) {
            return false;
        }

        if (filter.jobPositionId() != null
                && !filter.jobPositionId().equals(row.employee().getJobPosition().getId())) {
            return false;
        }

        if (hasText(filter.unit())
                && (row.rule().getUnit() == null || !row.rule().getUnit().equalsIgnoreCase(filter.unit()))) {
            return false;
        }

        if (hasText(filter.area())
                && (row.rule().getArea() == null || !row.rule().getArea().equalsIgnoreCase(filter.area()))) {
            return false;
        }

        if (filter.expirationFrom() != null
                && (row.expiration() == null || row.expiration().isBefore(filter.expirationFrom()))) {
            return false;
        }

        return filter.expirationTo() == null
                || (row.expiration() != null && !row.expiration().isAfter(filter.expirationTo()));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private TrainingMatrixEntryDTO toEntryDTO(MatrixRow row) {
        Employee employee = row.employee();
        MandatoryTraining rule = row.rule();

        return new TrainingMatrixEntryDTO(
                employee.getUserId(),
                employee.getUser().getName(),
                employee.getUserId().toString(),
                employee.getJobPosition().getName(),
                rule.getUnit(),
                employee.getDepartment().getName(),
                rule.getArea(),
                rule.getId(),
                rule.getTraining().getName(),
                row.last() == null ? null : row.last().date(),
                row.expiration(),
                row.recycling(),
                row.status(),
                row.last() == null ? "NENHUMA" : row.last().source()
        );
    }

    private TrainingMatrixAlertDTO toAlertDTO(MatrixRow row) {
        TrainingMatrixAlertType type = switch (row.status()) {
            case VENCIDO -> TrainingMatrixAlertType.VENCIDO;
            case PROXIMO_VENCIMENTO -> TrainingMatrixAlertType.PROXIMO_VENCIMENTO;
            default -> TrainingMatrixAlertType.PENDENTE;
        };

        String message = switch (row.status()) {
            case VENCIDO -> "Treinamento vencido em " + DATE_FORMAT.format(row.expiration());
            case PROXIMO_VENCIMENTO -> "Vence em " + DATE_FORMAT.format(row.expiration());
            default -> "Sem registro de conclusão válido";
        };

        return new TrainingMatrixAlertDTO(
                type,
                row.employee().getUser().getName(),
                row.rule().getTraining().getName(),
                row.expiration(),
                message
        );
    }

    private int severity(TrainingMatrixStatus status) {
        return switch (status) {
            case VENCIDO -> 0;
            case PENDENTE -> 1;
            case PROXIMO_VENCIMENTO -> 2;
            default -> 3;
        };
    }

    private record CompletionRecord(
            LocalDate date,
            UUID trainingId,
            UUID recordTypeId,
            String title,
            String source
    ) {
    }

    private record MatrixRow(
            Employee employee,
            MandatoryTraining rule,
            CompletionRecord last,
            LocalDate expiration,
            LocalDate recycling,
            TrainingMatrixStatus status
    ) {
    }

    private record MatrixData(List<MatrixRow> rows, int activeRules) {
    }
}
