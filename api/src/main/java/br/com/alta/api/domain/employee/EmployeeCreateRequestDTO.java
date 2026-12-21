package br.com.alta.api.domain.employee;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeCreateRequestDTO(
        @Valid
        @NotNull(message = "Os dados do usuário são obrigatórios.")
        EmployeeUserCreateRequestDTO user,

        @NotNull(message = "A data de admissão é obrigatória.")
        LocalDate admissionDate,

        @NotNull(message = "O cargo é obrigatório.")
        UUID jobPositionId,

        @NotNull(message = "O departamento é obrigatório.")
        UUID departmentId
) {
}
