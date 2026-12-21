package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.user.CreateUserDTO;
import br.com.alta.api.domain.user.Role;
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

    default CreateUserDTO toCreateUserDTO(EmployeeUserCreateRequestDTO dto) {
        return new CreateUserDTO(
                dto.name(),
                dto.email(),
                dto.password(),
                dto.cpf(),
                dto.birthDate(),
                dto.phoneNumber(),
                Role.EMPLOYEE
        );
    }
}
