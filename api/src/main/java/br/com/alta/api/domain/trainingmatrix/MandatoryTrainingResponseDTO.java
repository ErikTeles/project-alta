package br.com.alta.api.domain.trainingmatrix;

import java.util.UUID;

public record MandatoryTrainingResponseDTO(
        UUID id,
        UUID trainingId,
        String trainingName,
        String objective,
        String audience,
        String unit,
        String area,
        UUID departmentId,
        String departmentName,
        UUID jobPositionId,
        String jobPositionName,
        boolean appliesToAll,
        Integer validityMonths,
        Integer recyclingMonths,
        Integer minWorkloadHours,
        UUID responsibleId,
        String responsibleName,
        int alertDaysBefore,
        boolean active
) {
}
