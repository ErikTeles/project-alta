package br.com.alta.api.domain.user;

import java.time.LocalDate;
import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String name,
        String email,
        String cpf,
        LocalDate birthDate,
        String phoneNumber,
        Role role
) {
}
