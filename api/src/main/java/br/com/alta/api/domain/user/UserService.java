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
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Usuário com ID " + id + " não encontrado."));
    }

    @Transactional
    public User create(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ConstraintException("E-mail já cadastrado.");
        }

        if (userRepository.existsByCpf(dto.cpf())) {
            throw new ConstraintException("CPF já cadastrado.");
        }

        User user = userMapper.toEntity(dto, passwordEncoder.encode(dto.password()));

        return userRepository.save(user);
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
}
