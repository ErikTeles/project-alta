package br.com.alta.api.domain.occupationalrecords;

import java.util.UUID;

public record RecordTypeResponseDTO(
        UUID id,
        String name
) {
}
