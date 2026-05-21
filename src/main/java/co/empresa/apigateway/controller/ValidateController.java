package co.empresa.apigateway.controller;


import co.empresa.apigateway.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint interno — SOLO accesible desde NGINX (nunca expuesto al exterior).
 * NGINX envía aquí cada request protegido para validar el JWT.
 * Si responde 200 → NGINX continúa al microservicio.
 * Si responde 401 → NGINX devuelve error al cliente.
 */
@Slf4j
@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class ValidateController {

    private final JwtConfig jwtConfig;

    @GetMapping("/validate")
    public ResponseEntity<Void> validate(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader,
            HttpServletResponse response) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build();
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = jwtConfig.validateAndGetClaims(token);

            // Añade los claims como headers en la respuesta
            // NGINX los copia al request que va al microservicio
            response.setHeader("X-User-Id",    claims.getSubject());
            response.setHeader("X-User-Role",  (String) claims.get("role"));
            response.setHeader("X-User-Email", (String) claims.get("email"));

            return ResponseEntity.ok().build();  // 200 = token válido

        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token inválido: {}", e.getMessage());
            return ResponseEntity.status(401).build();  // 401 = rechazado
        }
    }

    // Health check del validador
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\":\"UP\"}");
    }
}
