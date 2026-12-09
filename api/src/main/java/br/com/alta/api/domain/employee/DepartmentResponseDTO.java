package br.com.alta.api.domain.employee;

import java.util.UUID;

public record DepartmentResponseDTO(
        UUID id,
        String name,
        boolean active
) {
}