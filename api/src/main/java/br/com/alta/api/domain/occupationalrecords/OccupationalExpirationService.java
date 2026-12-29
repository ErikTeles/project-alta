package br.com.alta.api.domain.occupationalrecords;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.jobPosition.JobPositionRequirement;
import br.com.alta.api.domain.requirement.Requirement;
import br.com.alta.api.domain.training.Training;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class OccupationalExpirationService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int WARN_WINDOW_30_DAYS = 30;
    private static final int WARN_WINDOW_60_DAYS = 60;

    private final EmployeeRepository employeeRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    @Transactional(readOnly = true)
    public ExpirationResponseDTO findExpirations(
            RecordType type,
            String q,
            ExpirationStatus status,
            int page,
            int size
    ) {
        RecordType selectedType = type != null ? type : RecordType.TRAINING;
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        LocalDate today = LocalDate.now();

        List<Employee> employees = employeeRepository.findAllActiveForExpirations();
        Set<UUID> userIds = employees.stream()
                .map(employee -> employee.getUser().getId())
                .collect(Collectors.toSet());
        Map<UUID, Map<UUID, List<OccupationalRecord>>> recordsByUserAndRequirement =
                recordsByUserAndRequirement(userIds, selectedType);

        Map<UUID, AdherenceAccumulator> adherenceByRequirement = new LinkedHashMap<>();
        Map<ExpirationStatus, Long> employeesByWorstStatus = new EnumMap<>(ExpirationStatus.class);
        List<ExpirationItemDTO> allRows = new ArrayList<>();
        long consideredEmployees = 0;

        for (Employee employee : employees) {
            UUID userId = employee.getUser().getId();
            Map<UUID, List<OccupationalRecord>> recordsByRequirement =
                    recordsByUserAndRequirement.getOrDefault(userId, Map.of());
            ExpirationStatus worstStatus = null;

            for (JobPositionRequirement jobPositionRequirement
                    : employee.getJobPosition().getRequirements()) {
                Requirement requirement = jobPositionRequirement.getRequirement();
                if (requirement.getType() != selectedType) {
                    continue;
                }

                boolean mandatory = Boolean.TRUE.equals(jobPositionRequirement.getIsMandatory());
                List<OccupationalRecord> records = recordsByRequirement.getOrDefault(
                        requirement.getId(), List.of());
                OccupationalRecord bestRecord = pickBest(records);

                if (bestRecord == null && !mandatory) {
                    continue;
                }

                boolean valid = isCurrentlyValid(bestRecord, today);

                adherenceByRequirement
                        .computeIfAbsent(requirement.getId(), id -> new AdherenceAccumulator(
                                requirement.getId(), requirement.getName()))
                        .register(valid);

                ExpirationStatus itemStatus = bestRecord == null
                        ? ExpirationStatus.NO_RECORD
                        : statusFor(bestRecord.getExpirationDate(), today);

                allRows.add(new ExpirationItemDTO(
                        employee.getId(),
                        employee.getUser().getName(),
                        employee.getDepartment().getName(),
                        employee.getJobPosition().getName(),
                        requirement.getId(),
                        requirement.getName(),
                        mandatory,
                        itemStatus,
                        bestRecord != null ? bestRecord.getExpirationDate() : null
                ));

                if (worstStatus == null || itemStatus.getPriority() < worstStatus.getPriority()) {
                    worstStatus = itemStatus;
                }
            }

            if (worstStatus != null) {
                consideredEmployees++;
                employeesByWorstStatus.merge(worstStatus, 1L, Long::sum);
            }
        }

        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        Stream<ExpirationItemDTO> filteredStream = allRows.stream();
        if (!query.isEmpty()) {
            filteredStream = filteredStream.filter(row ->
                    row.employeeName() != null
                            && row.employeeName().toLowerCase(Locale.ROOT).contains(query));
        }
        if (status != null) {
            filteredStream = filteredStream.filter(row -> row.status() == status);
        }

        List<ExpirationItemDTO> filteredRows = filteredStream
                .sorted(rowComparator())
                .toList();

        long totalElements = filteredRows.size();
        int totalPages = totalElements == 0
                ? 0
                : (int) Math.ceil(totalElements / (double) safeSize);
        int fromIndex = (int) Math.min((long) safePage * safeSize, totalElements);
        int toIndex = (int) Math.min((long) fromIndex + safeSize, totalElements);
        List<ExpirationItemDTO> content = new ArrayList<>(filteredRows.subList(fromIndex, toIndex));

        List<RequirementAdherenceDTO> adherence = adherenceByRequirement.values().stream()
                .map(AdherenceAccumulator::toDTO)
                .sorted(Comparator.comparingDouble(RequirementAdherenceDTO::percentage)
                        .thenComparing(
                                dto -> safeName(dto.requirementName()),
                                String.CASE_INSENSITIVE_ORDER))
                .toList();

        ExpirationSummaryDTO summary = new ExpirationSummaryDTO(
                employeesByWorstStatus.getOrDefault(ExpirationStatus.EXPIRED, 0L),
                employeesByWorstStatus.getOrDefault(ExpirationStatus.NO_RECORD, 0L),
                employeesByWorstStatus.getOrDefault(ExpirationStatus.DUE_30, 0L),
                employeesByWorstStatus.getOrDefault(ExpirationStatus.DUE_60, 0L),
                employeesByWorstStatus.getOrDefault(ExpirationStatus.OK, 0L)
        );

        return new ExpirationResponseDTO(
                LocalDateTime.now(),
                consideredEmployees,
                summary,
                content,
                new ExpirationPageDTO(safeSize, totalElements, totalPages, safePage),
                adherence
        );
    }

    private Map<UUID, Map<UUID, List<OccupationalRecord>>> recordsByUserAndRequirement(
            Collection<UUID> userIds,
            RecordType type
    ) {
        if (userIds.isEmpty()) {
            return Map.of();
        }

        List<OccupationalRecord> records = occupationalRecordRepository
                .findAllForExpirationByUserIdsAndRecordType(userIds, type);
        Map<UUID, Map<UUID, List<OccupationalRecord>>> grouped = new HashMap<>();

        for (OccupationalRecord record : records) {
            UUID userId = record.getEmployee().getUser().getId();

            if (type == RecordType.TRAINING) {
                Training training = record.getTraining();
                if (training == null) {
                    continue;
                }
                for (Requirement requirement : training.getRequirements()) {
                    if (requirement.getType() == type) {
                        addRecord(grouped, userId, requirement.getId(), record);
                    }
                }
            } else {
                Requirement requirement = record.getRequirement();
                if (requirement != null && requirement.getType() == type) {
                    addRecord(grouped, userId, requirement.getId(), record);
                }
            }
        }

        return grouped;
    }

    private void addRecord(
            Map<UUID, Map<UUID, List<OccupationalRecord>>> grouped,
            UUID userId,
            UUID requirementId,
            OccupationalRecord record
    ) {
        grouped.computeIfAbsent(userId, ignored -> new HashMap<>())
                .computeIfAbsent(requirementId, ignored -> new ArrayList<>())
                .add(record);
    }

    private OccupationalRecord pickBest(List<OccupationalRecord> records) {
        if (records.isEmpty()) {
            return null;
        }

        return records.stream()
                .max(Comparator
                        .comparing(
                                OccupationalRecord::getExpirationDate,
                                Comparator.<LocalDate>nullsLast(Comparator.naturalOrder()))
                        .thenComparing(
                                OccupationalRecord::getPerformedAt,
                                Comparator.<LocalDate>nullsFirst(Comparator.naturalOrder())))
                .orElse(null);
    }

    private boolean isCurrentlyValid(OccupationalRecord record, LocalDate today) {
        if (record == null) {
            return false;
        }
        LocalDate expirationDate = record.getExpirationDate();
        return expirationDate == null || !expirationDate.isBefore(today);
    }

    private ExpirationStatus statusFor(LocalDate expirationDate, LocalDate today) {
        if (expirationDate == null) {
            return ExpirationStatus.OK;
        }
        if (expirationDate.isBefore(today)) {
            return ExpirationStatus.EXPIRED;
        }
        if (!expirationDate.isAfter(today.plusDays(WARN_WINDOW_30_DAYS))) {
            return ExpirationStatus.DUE_30;
        }
        if (!expirationDate.isAfter(today.plusDays(WARN_WINDOW_60_DAYS))) {
            return ExpirationStatus.DUE_60;
        }
        return ExpirationStatus.OK;
    }

    private Comparator<ExpirationItemDTO> rowComparator() {
        return Comparator
                .comparingInt((ExpirationItemDTO item) -> item.status().getPriority())
                .thenComparing(
                        ExpirationItemDTO::expirationDate,
                        Comparator.<LocalDate>nullsLast(Comparator.naturalOrder()))
                .thenComparing(
                        item -> safeName(item.employeeName()),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(
                        item -> safeName(item.requirementName()),
                        String.CASE_INSENSITIVE_ORDER);
    }

    private String safeName(String name) {
        return name == null ? "" : name;
    }

    private static final class AdherenceAccumulator {
        private final UUID requirementId;
        private final String requirementName;
        private long totalEmployees;
        private long validEmployees;

        private AdherenceAccumulator(UUID requirementId, String requirementName) {
            this.requirementId = requirementId;
            this.requirementName = requirementName;
        }

        private void register(boolean valid) {
            totalEmployees++;
            if (valid) {
                validEmployees++;
            }
        }

        private RequirementAdherenceDTO toDTO() {
            double percentage = totalEmployees == 0
                    ? 0.0
                    : Math.round((validEmployees * 1000.0) / totalEmployees) / 10.0;
            return new RequirementAdherenceDTO(
                    requirementId,
                    requirementName,
                    validEmployees,
                    totalEmployees,
                    percentage
            );
        }
    }
}
