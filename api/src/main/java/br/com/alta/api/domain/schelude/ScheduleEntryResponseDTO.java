package br.com.alta.api.domain.schelude;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduleEntryResponseDTO(
        UUID id,
        UUID employeeId,
        String employeeName,
        LocalDate workDate,
        LocalDate weekStart,
        ScheduleEntryType entryType,
        ScheduleStatus status,
        UUID createdBy
) {
}
