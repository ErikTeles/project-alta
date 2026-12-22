package br.com.alta.api.domain.schelude;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduleEntryResponseDTO(
        UUID id,
        UUID employeeId,
        UUID userId,
        String employeeName,
        LocalDate workDate,
        LocalDate weekStart,
        ScheduleEntryType entryType,
        UUID shiftId,
        String shiftName,
        ScheduleStatus status,
        UUID createdBy
) {
}
