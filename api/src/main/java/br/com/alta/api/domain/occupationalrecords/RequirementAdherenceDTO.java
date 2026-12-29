package br.com.alta.api.domain.occupationalrecords;

import java.util.UUID;

public record RequirementAdherenceDTO(
        UUID requirementId,
        String requirementName,
        long validEmployees,
        long totalEmployees,
        double percentage
) {
}
