package br.com.alta.api.domain.training;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface TrainingMapper {

    @Mapping(target = "recordTypeId", source = "recordType.id")
    @Mapping(target = "recordTypeName", source = "recordType.name")
    TrainingResponseDTO toResponseDTO(Training training);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recordType", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : true)")
    Training toEntity(TrainingRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recordType", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : training.getActive())")
    void updateEntity(TrainingRequestDTO dto, @MappingTarget Training training);
}
