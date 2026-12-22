package br.com.alta.api.domain.employee;

import java.util.List;

public record EmployeeListResponseDTO(
        List<EmployeeSummaryDTO> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        Summary summary
) {
    public record Summary(long totalEmployees, long totalDepartments) {
    }
}
