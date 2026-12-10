package br.com.alta.api.domain.user;

import br.com.alta.api.domain.auth.LoginRequestDTO;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.InvalidCredentialsException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import br.com.alta.api.infra.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponseDTO findById(UUID id) {
        return toResponseDTO(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public User findEntityById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Usuário com ID " + id + " não encontrado."));
    }

    @Transactional
    public UserResponseDTO createUser(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ConstraintException("E-mail já cadastrado.");
        }

        if (userRepository.existsByCpf(dto.cpf())) {
            throw new ConstraintException("CPF já cadastrado.");
        }

        String encodedPassword = passwordEncoder.encode(dto.password());

        User user = new User(dto.name(), dto.email(), encodedPassword, dto.cpf(), dto.birthDate(), dto.phoneNumber(), dto.role());

        User saved = userRepository.save(user);

        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public User authenticate(LoginRequestDTO dto) {
        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new InvalidCredentialsException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            throw new InvalidCredentialsException("E-mail ou senha inválidos.");
        }

        return user;
    }

    @Transactional(readOnly = true)
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !(authentication.getPrincipal() instanceof User user)) {
            throw new UnauthorizedException("Usuário não autenticado.");
        }

        return user;
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findAuthenticatedUser() {
        return toResponseDTO(getAuthenticatedUser());
    }

    private UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCpf(),
                user.getBirthDate(),
                user.getPhoneNumber(),
                user.getRole());
    }
}
