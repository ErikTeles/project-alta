package br.com.alta.api.domain.training;

import java.util.List;
import java.util.UUID;

public record TrainingResponseDTO(
        UUID id,
        String name,
        String description,
        Integer workload,
        Integer validityPeriod,
        Boolean active,
        List<UUID> requirementIds
) {
}
