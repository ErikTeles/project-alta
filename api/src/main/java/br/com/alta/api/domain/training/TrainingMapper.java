package br.com.alta.api.domain.training;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface TrainingMapper {

    @Mapping(
            target = "requirementIds",
            expression = "java(training.getRequirements().stream().map(br.com.alta.api.domain.requirement.Requirement::getId).sorted().toList())"
    )
    TrainingResponseDTO toResponseDTO(Training training);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : true)")
    @Mapping(target = "requirements", ignore = true)
    Training toEntity(TrainingRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : training.getActive())")
    @Mapping(target = "requirements", ignore = true)
    void updateEntity(TrainingRequestDTO dto, @MappingTarget Training training);
}
