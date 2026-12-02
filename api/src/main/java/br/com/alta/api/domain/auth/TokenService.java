package br.com.alta.api.domain.auth;

import br.com.alta.api.domain.user.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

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

    public UUID validateToken(String token) {
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(secret))
                .withIssuer("alta-api")
                .build()
                .verify(token);

        String subject = decodedJWT.getSubject();

        if (subject == null) {
            throw new JWTVerificationException("Token sem subject.");
        }

        return UUID.fromString(subject);
    }

    public long getExpiration(boolean rememberMe) {
        return rememberMe ? rememberMeExpiration : defaultExpiration;
    }

    private Instant generateExpirationInstant(boolean rememberMe) {
        return Instant.now().plusMillis(getExpiration(rememberMe));
    }
}
