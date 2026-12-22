package br.com.alta.api.domain.instructor;

import java.util.UUID;

public record InstructorResponseDTO(
        UUID id,
        String name,
        String cpf,
        String email,
        String phoneNumber,
        String specialization
) {
}
