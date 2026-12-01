package br.com.alta.api.domain.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.util.Date;

public record RegisterRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String name,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "O e-mail deve ser válido.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres.")
        String password,

        @NotBlank(message = "O CPF é obrigatório.")
        @CPF(message = "O CPF deve ser válido.")
        String cpf,

        @NotNull(message = "A data de nascimento é obrigatória.")
        Date birthDte,

        @NotBlank(message = "O telefone é obrigatório.")
        @Size(min = 11, max = 11, message = "O telefone deve ter 11 caracteres.")
        String phoneNumber,

        @NotNull(message = "O perfil é obrigatório.")
        Role role
) {
}
