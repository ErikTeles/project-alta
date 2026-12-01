package br.com.alta.api.domain.user;

import br.com.alta.api.domain.auth.LoginRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.Transient;

@Service
@RequiredArgsConstructor
public class UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Transactional()
    public void register() {

    }

    // TODO: implementar exceção customizada
    @Transactional(readOnly = true)
    public User authenticate(LoginRequestDTO dto) {

        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UsernameNotFoundException("E-mail ou senha inválidos.")); // TODO

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            throw new UsernameNotFoundException("E-mail ou senha inválidos."); // TODO
        }

        return user;
    }
}
