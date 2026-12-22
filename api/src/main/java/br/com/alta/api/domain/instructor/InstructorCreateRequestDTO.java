package br.com.alta.api.domain.instructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InstructorCreateRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
        String name,

        @NotBlank(message = "O CPF é obrigatório.")
        @Pattern(regexp = "^\\d{11}$", message = "O CPF deve conter 11 dígitos.")
        String cpf,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,

        @Pattern(regexp = "^$|^\\d{11}$", message = "O telefone deve conter 11 dígitos.")
        String phoneNumber,

        @NotBlank(message = "A especialização é obrigatória.")
        @Size(max = 255, message = "A especialização deve ter no máximo 255 caracteres.")
        String specialization
) {
}
