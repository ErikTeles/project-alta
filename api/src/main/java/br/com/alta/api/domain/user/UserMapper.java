package br.com.alta.api.domain.user;

import br.com.alta.api.domain.auth.UserSessionDTO;
import org.mapstruct.Mapper;

@Mapper
public interface UserMapper {
    UserResponseDTO toResponseDTO(User user);

    UserSessionDTO toSessionResponseDTO(User user);

    default User toEntity(CreateUserDTO dto, String encodedPassword) {
        return new User(null, dto.name(), dto.email(), encodedPassword, dto.cpf(), dto.birthDate(), dto.phoneNumber(), dto.role());
    }
}
