package br.com.alta.api.domain.training;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record TrainingSessionParticipantsRequestDTO(
        @NotNull(message = "A lista de colaboradores é obrigatória.")
        List<UUID> employeeIds
) {
}
