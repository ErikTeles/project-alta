package br.com.alta.api.domain.trainingmatrix;

import java.time.LocalDate;

public record TrainingMatrixAlertDTO(
        TrainingMatrixAlertType type,
        String employeeName,
        String trainingName,
        LocalDate referenceDate,
        String message
) {
}
