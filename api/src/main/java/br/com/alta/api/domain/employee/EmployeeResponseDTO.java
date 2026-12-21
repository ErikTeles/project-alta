package br.com.alta.api.domain.employee;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeResponseDTO(
        UUID id,
        UUID userId,
        String name,
        String email,
        String cpf,
        LocalDate admissionDate,
        LocalDate terminationDate,
        boolean active,
        UUID departmentId,
        String departmentName,
        UUID jobPositionId,
        String jobPositionName
) {
}
