package co.empresa.apigateway.config;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.Key;

@Slf4j
@Component
public class JwtConfig {

    @Value("${jwt.secret}")
    private String secret;

    // Devuelve la clave de firma
    public Key getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Valida el token y devuelve los Claims.
     * Lanza JwtException si el token es inválido, expirado o manipulado.
     */
    public Claims validateAndGetClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)  // Lanza excepción si es inválido
                .getBody();
    }

    // Extrae solo el userId del token
    public String extractUserId(String token) {
        return validateAndGetClaims(token).getSubject();
    }

    // Extrae el rol del usuario (BUYER, ORGANIZER, LOGISTICS, ADMIN)
    public String extractRole(String token) {
        return (String) validateAndGetClaims(token).get("role");
    }
}