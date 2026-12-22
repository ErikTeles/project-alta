package br.com.alta.api.domain.training;

import jakarta.validation.constraints.NotNull;

public record ParticipantAttendanceRequestDTO(
        @NotNull(message = "A presença é obrigatória.")
        Boolean present
) {
}
