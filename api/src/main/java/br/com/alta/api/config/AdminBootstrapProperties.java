package br.com.alta.api.config;

import br.com.alta.api.domain.user.Role;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

@Validated
@ConfigurationProperties(prefix = "app.bootstrap.admin")
public record AdminBootstrapProperties(
        boolean enabled,
        String name,
        String email,
        String password,
        String cpf,
        String phoneNumber,
        LocalDate birthDate,
        Role role
) {
    public AdminBootstrapProperties {
        if (role == null) {
            role = Role.ADMIN;
        }
    }
}
