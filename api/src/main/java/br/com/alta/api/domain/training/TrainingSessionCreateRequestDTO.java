package br.com.alta.api.domain.training;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record TrainingSessionCreateRequestDTO(
        @NotNull(message = "O treinamento é obrigatório.")
        UUID trainingId,

        @NotNull(message = "A data é obrigatória.")
        LocalDate date,

        @NotNull(message = "O horário de início é obrigatório.")
        LocalTime startTime,

        @NotNull(message = "O horário de término é obrigatório.")
        LocalTime endTime,

        @NotNull(message = "A carga horária é obrigatória.")
        @Positive(message = "A carga horária deve ser maior que zero.")
        Integer workload,

        String location,

        @Positive(message = "A capacidade deve ser maior que zero.")
        Integer capacity,

        TrainingStatus status,

        List<UUID> instructorIds,

        List<UUID> employeeIds
) {
}
