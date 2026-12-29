package br.com.alta.api.domain.occupationalrecords;

import org.springframework.stereotype.Component;

@Component
public class OccupationalRecordMapper {

    public OccupationalRecordResponseDTO toResponseDTO(OccupationalRecord record, File file) {
        return new OccupationalRecordResponseDTO(
                record.getId(),
                record.getTitle(),
                record.getPerformedAt(),
                record.getExpirationDate(),
                record.getRecordType(),
                record.getEmployee().getId(),
                record.getRequirement() != null ? record.getRequirement().getId() : null,
                record.getTraining() != null ? record.getTraining().getId() : null,
                record.getEmployeeTraining() != null ? record.getEmployeeTraining().getId() : null,
                file != null
                        ? new OccupationalRecordResponseDTO.FileRef(file.getId(), file.getName(), file.getContentType())
                        : null
        );
    }
}
