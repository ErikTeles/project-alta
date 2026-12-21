package br.com.alta.api.domain.shift;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface ShiftMapper {
    ShiftResponseDTO toResponseDTO(Shift shift);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : true)")
    Shift toEntity(ShiftRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(dto.active() != null ? dto.active() : shift.isActive())")
    void updateEntity(ShiftRequestDTO dto, @MappingTarget Shift shift);
}
