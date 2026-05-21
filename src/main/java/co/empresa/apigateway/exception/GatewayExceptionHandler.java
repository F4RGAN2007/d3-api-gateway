package co.empresa.apigateway.exception;



import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GatewayExceptionHandler {

    // Token expirado — mensaje específico para que el cliente sepa que debe renovar
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwt(ExpiredJwtException ex) {
        log.warn("Token expirado: {}", ex.getMessage());
        return buildResponse(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED",
                "El token ha expirado. Por favor inicia sesión nuevamente.");
    }

    // Token inválido (firma incorrecta, manipulado, etc.)
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidJwt(JwtException ex) {
        log.warn("Token inválido: {}", ex.getMessage());
        return buildResponse(HttpStatus.UNAUTHORIZED, "TOKEN_INVALID",
                "Token inválido.");
    }

    // Acceso denegado por rol insuficiente
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(Exception ex) {
        log.warn("Acceso denegado: {}", ex.getMessage());
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN",
                "No tiene permisos para realizar esta acción.");
    }

    // Cualquier error no controlado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Error inesperado en gateway: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "GATEWAY_ERROR",
                "Error interno del gateway.");
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status,
                                                              String error,
                                                              String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status",    status.value(),
                "error",     error,
                "message",   message
        ));
    }
}
