package br.com.alta.api.controller;

import br.com.alta.api.domain.auth.AuthService;
import br.com.alta.api.domain.auth.LoginRequestDTO;
import br.com.alta.api.domain.auth.LoginResult;
import br.com.alta.api.domain.auth.UserSessionDTO;
import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Operações de autenticação")
public class AuthController {
    private static final String AUTH_COOKIE = "access_token";

    private final AuthService authService;
    private final UserMapper userMapper;

    @Value("${api.security.cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/login")
    @Operation(summary = "Realizar login", description = "Autentica o usuário, define o cookie HTTP-only access_token e retorna a sessão autenticada.")
    public ResponseEntity<UserSessionDTO> login(@RequestBody @Valid LoginRequestDTO dto) {
        LoginResult result = authService.login(dto);

        ResponseCookie cookie = buildAuthCookie(result.token(), authService.getTokenExpiration(dto.rememberMe()));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(userMapper.toSessionResponseDTO(result.user()));
    }

    @GetMapping("/me")
    @Operation(summary = "Obter sessão autenticada", description = "Retorna os dados da sessão do usuário autenticado pelo cookie access_token.")
    public ResponseEntity<UserSessionDTO> me(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(userMapper.toSessionResponseDTO(user));
    }

    @PostMapping("/logout")
    @Operation(summary = "Encerrar sessão", description = "Remove o cookie HTTP-only access_token.")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie = buildAuthCookie("", 0);

        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    private ResponseCookie buildAuthCookie(String value, long maxAgeMillis) {
        return ResponseCookie.from(AUTH_COOKIE, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(maxAgeMillis))
                .build();
    }
}