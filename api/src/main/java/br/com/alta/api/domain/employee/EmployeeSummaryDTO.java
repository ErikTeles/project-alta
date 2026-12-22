package br.com.alta.api.domain.employee;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EmployeeSummaryDTO(
        UUID id,
        UUID userId,
        String name,
        String cpfMasked,
        DepartmentRef department,
        JobPositionRef jobPosition,
        List<EmployeeTrainingSummaryDTO> trainings,
        LocalDate nextDueDate,
        String nextDueTrainingName,
        EmployeeSituation situation
) {
    public record DepartmentRef(UUID id, String name) {
    }

    public record JobPositionRef(UUID id, String name) {
    }
}
