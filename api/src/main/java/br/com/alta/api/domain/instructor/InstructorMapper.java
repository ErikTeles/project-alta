package br.com.alta.api.domain.instructor;

import org.springframework.stereotype.Component;

@Component
public class InstructorMapper {

    public Instructor toEntity(InstructorCreateRequestDTO dto) {
        return new Instructor(
                null,
                dto.name().trim(),
                dto.cpf(),
                dto.email().trim(),
                normalizePhoneNumber(dto.phoneNumber()),
                dto.specialization().trim()
        );
    }

    public InstructorResponseDTO toResponseDTO(Instructor instructor) {
        return new InstructorResponseDTO(
                instructor.getId(),
                instructor.getName(),
                instructor.getCpf(),
                instructor.getEmail(),
                instructor.getPhoneNumber(),
                instructor.getSpecialization()
        );
    }

    public InstructorSummaryDTO toSummaryDTO(Instructor instructor) {
        return new InstructorSummaryDTO(
                instructor.getId(),
                instructor.getName(),
                maskCpf(instructor.getCpf()),
                instructor.getEmail(),
                instructor.getPhoneNumber(),
                instructor.getSpecialization()
        );
    }

    private String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return null;
        }
        return phoneNumber;
    }

    private String maskCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }
}
