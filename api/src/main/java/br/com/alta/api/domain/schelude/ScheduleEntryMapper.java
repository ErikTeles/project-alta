package br.com.alta.api.domain.schelude;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ScheduleEntryMapper {

    @Mapping(target = "employeeId", source = "employee.userId")
    @Mapping(target = "employeeName", source = "employee.user.name")
    @Mapping(target = "shiftId", source = "shift.id")
    @Mapping(target = "shiftName", source = "shift.name")
    @Mapping(target = "createdBy", source = "createdBy.id")
    ScheduleEntryResponseDTO toResponseDTO(ScheduleEntry scheduleEntry);
}
