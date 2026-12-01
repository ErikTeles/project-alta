package br.com.alta.api.domain.auth;

import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final TokenService tokenService;

    public String login(LoginRequestDTO dto) {
        User user = userService.authenticate(dto);

        return tokenService.generateToken(user, dto.rememberMe());
    }

    public long getTokenExpiration(boolean rememberMe) {
        return tokenService.getExpiration(rememberMe);
    }
}
