package br.com.alta.api.domain.occupationalrecords;

import java.time.LocalDateTime;
import java.util.List;

public record ExpirationResponseDTO(
        LocalDateTime generatedAt,
        long totalEmployees,
        ExpirationSummaryDTO summary,
        List<ExpirationItemDTO> content,
        ExpirationPageDTO page,
        List<RequirementAdherenceDTO> adherence
) {
}
