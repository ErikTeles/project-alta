package br.com.alta.api.domain.employee;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface EmployeeMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "cpf", source = "user.cpf")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "jobPositionId", source = "jobPosition.id")
    @Mapping(target = "jobPositionName", source = "jobPosition.name")
    EmployeeResponseDTO toResponseDTO(Employee employee);
}
