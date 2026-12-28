package br.com.alta.api.domain.requirement;

import br.com.alta.api.domain.occupationalrecords.RecordType;

import java.util.UUID;

public record RequirementResponseDTO(
        UUID id,
        String name,
        String description,
        RecordType type
) {
}