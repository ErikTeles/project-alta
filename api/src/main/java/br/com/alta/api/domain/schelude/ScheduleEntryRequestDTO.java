package br.com.alta.api.domain.schelude;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduleEntryRequestDTO(
        @NotNull(message = "O funcionário é obrigatório.")
        UUID employeeId,

        @NotNull(message = "A data de trabalho é obrigatória.")
        LocalDate workDate,

        @NotNull(message = "O tipo de lançamento é obrigatório.")
        ScheduleEntryType entryType,

        UUID shiftId
) {
}
