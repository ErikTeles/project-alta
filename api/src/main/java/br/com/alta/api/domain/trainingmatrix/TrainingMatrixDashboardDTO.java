package br.com.alta.api.domain.trainingmatrix;

public record TrainingMatrixDashboardDTO(
        long totalMandatoryTrainings,
        long activeEmployees,
        long employeesWithPending,
        long expiredTrainings,
        long expiringSoonTrainings,
        long employeesWithRequirements,
        long compliantEmployees,
        double compliancePercentage
) {
}
