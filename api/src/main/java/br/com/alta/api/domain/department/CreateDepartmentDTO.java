package br.com.alta.api.domain.department;

import jakarta.validation.constraints.NotBlank;

public record CreateDepartmentDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String name
) {
}
