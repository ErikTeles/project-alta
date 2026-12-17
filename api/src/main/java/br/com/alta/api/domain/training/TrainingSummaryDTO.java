package br.com.alta.api.domain.training;

import java.util.UUID;

public record TrainingSummaryDTO(
        UUID id,
        String name,
        String description,
        Integer workload,
        Integer validityPeriod,
        boolean active,
        UUID recordTypeId,
        String recordTypeName
) {
}
