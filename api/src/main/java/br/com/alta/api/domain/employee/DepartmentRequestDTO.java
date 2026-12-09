package br.com.alta.api.domain.employee;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String name
) {
}
