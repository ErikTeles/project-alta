package br.com.alta.api.domain.schelude;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ScheduleEntryUpdateDTO(
        @NotNull(message = "O tipo de lançamento é obrigatório.")
        ScheduleEntryType entryType,

        UUID shiftId,

        @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres.")
        String reason
) {
}
