package br.com.alta.api.domain.user;

import org.mapstruct.Mapper;

@Mapper
public interface UserMapper {
    UserResponseDTO toResponseDTO(User user);
}
