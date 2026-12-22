package br.com.alta.api.domain.employee;

public record EmployeeListSummaryDTO(
        long totalEmployees,
        long totalDepartments
) {
}
