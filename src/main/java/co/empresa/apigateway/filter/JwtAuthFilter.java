package co.empresa.apigateway.filter;



import co.empresa.apigateway.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtConfig jwtConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Solo actúa sobre /internal/validate (llamado por NGINX)
        if (!path.equals("/internal/validate")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Request sin token en path {}", path);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Token requerido\"}");
            return;
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = jwtConfig.validateAndGetClaims(token);

            // Pasa los datos al response headers para que NGINX los propague
            // El microservicio destino recibirá X-User-Id y X-User-Role
            response.setHeader("X-User-Id",   claims.getSubject());
            response.setHeader("X-User-Role", (String) claims.get("role"));
            response.setHeader("X-User-Email",(String) claims.get("email"));

            log.debug("JWT válido — userId={} role={}",
                    claims.getSubject(), claims.get("role"));

            response.setStatus(HttpServletResponse.SC_OK);

        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT inválido: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(
                    "{\"error\":\"Token inválido o expirado\"}");
        }
    }
}
