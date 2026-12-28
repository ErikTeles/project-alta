package br.com.alta.api.domain.requirement;

import br.com.alta.api.domain.occupationalrecords.RecordType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequirementRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String name,

        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
        String description,

        RecordType type) {
}
