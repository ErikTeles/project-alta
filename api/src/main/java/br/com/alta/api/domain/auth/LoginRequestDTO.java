package br.com.alta.api.domain.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "O e-mail deve ser válido.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        String password,

        boolean rememberMe
) {
    public LoginRequestDTO(String email, String password) {
        this(email, password, false);
    }
}
