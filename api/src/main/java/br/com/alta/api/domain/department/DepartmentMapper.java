package br.com.alta.api.domain.department;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper
public interface DepartmentMapper {
    DepartmentResponseDTO toResponseDTO(Department department);

    default Department toEntity(CreateDepartmentDTO dto) {
        return new Department(null, dto.name(), true);
    }

    void updateEntity(CreateDepartmentDTO dto, @MappingTarget Department department);
}
