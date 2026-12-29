package br.com.alta.api.domain.occupationalrecords;

import java.time.LocalDate;
import java.util.UUID;

public record ExpirationItemDTO(
        UUID employeeId,
        String employeeName,
        String departmentName,
        String jobPositionName,
        UUID requirementId,
        String requirementName,
        boolean isMandatory,
        ExpirationStatus status,
        LocalDate expirationDate
) {
}
