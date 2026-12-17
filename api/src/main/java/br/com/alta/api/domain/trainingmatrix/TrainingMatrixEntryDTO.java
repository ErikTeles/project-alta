package br.com.alta.api.domain.trainingmatrix;

import java.time.LocalDate;
import java.util.UUID;

public record TrainingMatrixEntryDTO(
        UUID employeeId,
        String employeeName,
        String registration,
        String jobPosition,
        String unit,
        String department,
        String area,
        UUID mandatoryTrainingId,
        String trainingName,
        LocalDate lastCompletionDate,
        LocalDate expirationDate,
        LocalDate nextRecyclingDate,
        TrainingMatrixStatus status,
        String source
) {
}
