package br.com.alta.api.domain.jobPosition;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface JobPositionMapper {
    JobPositionResponseDTO toResponseDTO(JobPosition jobPosition);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "requirements", ignore = true)
    JobPosition toEntity(CreateJobPositionDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "requirements", ignore = true)
    void updateEntity(CreateJobPositionDTO dto, @MappingTarget JobPosition jobPosition);
}
