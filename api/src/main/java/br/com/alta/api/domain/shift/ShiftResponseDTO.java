package br.com.alta.api.domain.shift;

import java.time.LocalTime;
import java.util.UUID;

public record ShiftResponseDTO(
        UUID id,
        String name,
        LocalTime startTime,
        LocalTime endTime,
        boolean crossesMidnight,
        boolean active
) {
}
