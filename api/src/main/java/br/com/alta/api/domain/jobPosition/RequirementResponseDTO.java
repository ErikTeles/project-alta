package br.com.alta.api.domain.jobPosition;

import java.util.UUID;

public record RequirementResponseDTO(
        UUID id,
        String name,
        String description
) {
}