package br.com.alta.api.config;

import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(AdminBootstrapProperties.class)
@ConditionalOnProperty(name = "app.bootstrap.admin.enabled", havingValue = "true")
public class AdminBootstrapConfig {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminBootstrapProperties properties;

    @Bean
    public ApplicationRunner bootstrapAdminRunner() {
        return args -> createInitialAdmin();
    }

    private void createInitialAdmin() {
        validateProperties();

        String email = properties.email().trim();
        if (userRepository.existsByEmail(email)) {
            log.info("Bootstrap admin já existe; criação ignorada.");
            return;
        }

        try {
            User admin = new User(
                    null,
                    properties.name().trim(),
                    email,
                    passwordEncoder.encode(properties.password()),
                    normalizeCpf(properties.cpf()),
                    properties.birthDate(),
                    normalizePhoneNumber(properties.phoneNumber()),
                    properties.role()
            );

            userRepository.save(admin);
            log.info("Bootstrap admin criado com sucesso.");
        } catch (DataIntegrityViolationException ex) {
            log.info("Bootstrap admin não criado devido a conflito de dados; provável criação concorrente.");
        }
    }

    private void validateProperties() {
        requireText(properties.name(), "app.bootstrap.admin.name");
        requireText(properties.email(), "app.bootstrap.admin.email");
        requireText(properties.password(), "app.bootstrap.admin.password");
        requireText(properties.cpf(), "app.bootstrap.admin.cpf");

        if (properties.password().length() < 8) {
            throw new IllegalStateException("app.bootstrap.admin.password deve ter no mínimo 8 caracteres.");
        }

        String cpf = normalizeCpf(properties.cpf());
        if (cpf.length() != 11 || !isValidCpf(cpf)) {
            throw new IllegalStateException("app.bootstrap.admin.cpf deve ser um CPF válido com 11 dígitos.");
        }

        String phoneNumber = normalizePhoneNumber(properties.phoneNumber());
        if (phoneNumber != null && phoneNumber.length() != 11) {
            throw new IllegalStateException("app.bootstrap.admin.phone-number deve ter 11 dígitos.");
        }
    }

    private void requireText(String value, String propertyName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(propertyName + " é obrigatório quando app.bootstrap.admin.enabled=true.");
        }
    }

    private String normalizeCpf(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }

    private String normalizePhoneNumber(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber)) {
            return null;
        }
        String normalized = phoneNumber.replaceAll("\\D", "");
        return StringUtils.hasText(normalized) ? normalized : null;
    }

    private boolean isValidCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateCpfDigit(cpf, 9, 10);
        int secondDigit = calculateCpfDigit(cpf, 10, 11);
        return firstDigit == Character.getNumericValue(cpf.charAt(9))
                && secondDigit == Character.getNumericValue(cpf.charAt(10));
    }

    private int calculateCpfDigit(String cpf, int length, int initialWeight) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (initialWeight - i);
        }
        int remainder = (sum * 10) % 11;
        return remainder == 10 ? 0 : remainder;
    }
}
