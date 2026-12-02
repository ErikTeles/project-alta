package br.com.alta.api.controller;

import br.com.alta.api.domain.auth.AuthService;
import br.com.alta.api.domain.auth.LoginRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
    @Tag(name = "Autenticação", description = "Operações de autenticação")
public class AuthController {
    private static final String AUTH_COOKIE = "access_token";

    private final AuthService authService;

    @Value("${api.security.cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/login")
    @Operation(
            summary = "Realizar login",
            description = "Autentica o usuário e define o cookie HTTP-only access_token."
    )
    public ResponseEntity<Void> login(@RequestBody @Valid LoginRequestDTO dto) {
        String token = authService.login(dto);

        ResponseCookie cookie = ResponseCookie.from(AUTH_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(authService.getTokenExpiration(dto.rememberMe())))
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }
}
