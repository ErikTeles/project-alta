package br.com.alta.api.domain.auth;

import br.com.alta.api.domain.user.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TokenService {
    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${api.security.token.default-expiration}")
    private Long defaultExpiration;

    @Value("${api.security.token.remember-me-expiration}")
    private Long rememberMeExpiration;

    public String generateToken(User user, boolean rememberMe) {
        Algorithm algorithm = Algorithm.HMAC256(secret);

        return JWT.create()
                .withIssuer("alta-api")
                .withSubject(user.getId().toString())
                .withExpiresAt(generateExpirationInstant(rememberMe))
                .withClaim("role", user.getRole().name())
                .sign(algorithm);
    }

    public long getExpiration(boolean rememberMe) {
        return rememberMe ? rememberMeExpiration : defaultExpiration;
    }

    private Instant generateExpirationInstant(boolean rememberMe) {
        return Instant.now().plusMillis(getExpiration(rememberMe));
    }
}
