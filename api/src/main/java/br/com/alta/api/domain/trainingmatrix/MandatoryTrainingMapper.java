package br.com.alta.api.domain.trainingmatrix;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface MandatoryTrainingMapper {

    @Mapping(source = "training.id", target = "trainingId")
    @Mapping(source = "training.name", target = "trainingName")
    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    @Mapping(source = "jobPosition.id", target = "jobPositionId")
    @Mapping(source = "jobPosition.name", target = "jobPositionName")
    @Mapping(source = "responsible.id", target = "responsibleId")
    @Mapping(source = "responsible.name", target = "responsibleName")
    MandatoryTrainingResponseDTO toResponseDTO(MandatoryTraining entity);
}
