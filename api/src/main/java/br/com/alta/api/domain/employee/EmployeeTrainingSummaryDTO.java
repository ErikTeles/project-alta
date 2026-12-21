package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.training.EmployeeTrainingStatus;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeTrainingSummaryDTO(
        UUID id,
        String name,
        LocalDate expirationDate,
        EmployeeTrainingStatus status
) {
}
