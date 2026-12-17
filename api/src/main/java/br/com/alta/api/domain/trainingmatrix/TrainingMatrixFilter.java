package br.com.alta.api.domain.trainingmatrix;

import java.time.LocalDate;

public record TrainingMatrixFilter(
        String unit,
        String area,
        java.util.UUID departmentId,
        java.util.UUID jobPositionId,
        LocalDate expirationFrom,
        LocalDate expirationTo
) {
}
