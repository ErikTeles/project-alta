package br.com.alta.api.domain.employee;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeChangeJobPositionRequestDTO(
        @NotNull(message = "O novo cargo é obrigatório.")
        UUID newJobPositionId,

        @NotNull(message = "O novo departamento é obrigatório.")
        UUID newDepartmentId,

        @NotNull(message = "A data de vigência é obrigatória.")
        LocalDate effectiveDate,

        LocalDate terminationDate
) {
}
