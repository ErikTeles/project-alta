package br.com.alta.api.domain.jobPosition;

import java.util.UUID;

public record JobPositionResponseDTO(
        UUID id,
        String name,
        String description
) {
}