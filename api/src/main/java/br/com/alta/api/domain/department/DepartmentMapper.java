package br.com.alta.api.domain.department;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface DepartmentMapper {
    DepartmentResponseDTO toResponseDTO(Department department);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    Department toEntity(CreateDepartmentDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CreateDepartmentDTO dto, @MappingTarget Department department);
}
