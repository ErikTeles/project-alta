package br.com.alta.api.domain.employee;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeUpdateRequestDTO(
        @NotNull(message = "A data de admissão é obrigatória.")
        LocalDate admissionDate,

        LocalDate terminationDate,

        @NotNull(message = "O status ativo é obrigatório.")
        Boolean active,

        @NotNull(message = "O cargo é obrigatório.")
        UUID jobPositionId,

        @NotNull(message = "O departamento é obrigatório.")
        UUID departmentId
) {
}
