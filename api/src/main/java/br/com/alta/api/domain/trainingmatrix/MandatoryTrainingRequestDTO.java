package br.com.alta.api.domain.trainingmatrix;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record MandatoryTrainingRequestDTO(
        @NotNull(message = "O treinamento é obrigatório.")
        UUID trainingId,

        @Size(max = 2000, message = "O objetivo deve ter no máximo 2000 caracteres.")
        String objective,

        @Size(max = 500, message = "O público-alvo deve ter no máximo 500 caracteres.")
        String audience,

        @Size(max = 120, message = "A unidade deve ter no máximo 120 caracteres.")
        String unit,

        @Size(max = 120, message = "A área deve ter no máximo 120 caracteres.")
        String area,

        UUID departmentId,

        UUID jobPositionId,

        boolean appliesToAll,

        @Positive(message = "O prazo de validade deve ser positivo.")
        Integer validityMonths,

        @Positive(message = "O intervalo de reciclagem deve ser positivo.")
        Integer recyclingMonths,

        @PositiveOrZero(message = "A carga horária mínima não pode ser negativa.")
        Integer minWorkloadHours,

        UUID responsibleUserId,

        @PositiveOrZero(message = "A antecedência do alerta não pode ser negativa.")
        int alertDaysBefore,

        boolean active
) {
}
