package br.com.alta.api.domain.training;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TrainingRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String name,

        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
        String description,

        @NotNull(message = "A carga horária é obrigatória.")
        @Positive(message = "A carga horária deve ser maior que zero.")
        Integer workload,

        @Positive(message = "O período de validade deve ser maior que zero.")
        Integer validityPeriod,

        Boolean active,

        @NotNull(message = "O tipo de registro é obrigatório.")
        UUID recordTypeId
) {
}
