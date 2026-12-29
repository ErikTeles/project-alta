package br.com.alta.api.domain.occupationalrecords;

import java.time.LocalDate;
import java.util.UUID;

public record OccupationalRecordResponseDTO(
        UUID id,
        String title,
        LocalDate performedAt,
        LocalDate expirationDate,
        RecordType recordType,
        UUID employeeId,
        UUID requirementId,
        UUID trainingId,
        UUID employeeTrainingId,
        FileRef file
) {
    public record FileRef(UUID id, String name, String contentType) {
    }
}
