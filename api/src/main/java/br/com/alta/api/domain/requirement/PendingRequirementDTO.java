package br.com.alta.api.domain.requirement;

import java.util.UUID;

public record PendingRequirementDTO(
        UUID requirementId,
        String name,
        String description,
        boolean isMandatory
) {
}
