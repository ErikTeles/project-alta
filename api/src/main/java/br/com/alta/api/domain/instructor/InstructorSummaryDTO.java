package br.com.alta.api.domain.instructor;

import java.util.UUID;

public record InstructorSummaryDTO(
        UUID id,
        String name,
        String cpfMasked,
        String email,
        String phoneNumber,
        String specialization
) {
}
