package br.com.alta.api.domain.employee;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeCreateRequestDTO(
        @NotNull(message = "O usuário é obrigatório.")
        UUID userId,

        @NotNull(message = "A data de admissão é obrigatória.")
        LocalDate admissionDate,

        @NotNull(message = "O cargo é obrigatório.")
        UUID jobPositionId,

        @NotNull(message = "O departamento é obrigatório.")
        UUID departmentId
) {
}
