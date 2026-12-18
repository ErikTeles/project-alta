package br.com.alta.api.domain.schelude;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ScheduleEntryUpdateDTO(
        @NotNull(message = "O tipo de lançamento é obrigatório.")
        ScheduleEntryType entryType,

        @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres.")
        String reason
) {
}
