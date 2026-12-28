package br.com.alta.api.domain.requirement;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface RequirementMapper {
    RequirementResponseDTO toResponseDTO(Requirement requirement);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "jobPositions", ignore = true)
    @Mapping(target = "type", expression = "java(dto.type() != null ? dto.type() : br.com.alta.api.domain.occupationalrecords.RecordType.TRAINING)")
    Requirement toEntity(RequirementRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "jobPositions", ignore = true)
    @Mapping(target = "type", expression = "java(dto.type() != null ? dto.type() : requirement.getType())")
    void updateEntity(RequirementRequestDTO dto, @MappingTarget Requirement requirement);
}
