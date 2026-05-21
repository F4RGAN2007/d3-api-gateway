package co.empresa.apigateway.filter;


import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@Order(1) // Se ejecuta primero, antes del filtro JWT
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        String requestId  = request.getHeader("X-Request-Id");
        String method     = request.getMethod();
        String uri        = request.getRequestURI();
        String clientIp   = getClientIp(request);
        String userAgent  = request.getHeader("User-Agent");

        // Log de entrada — antes de procesar
        log.info("→ IN  | id={} | {} {} | ip={} | ua={}",
                requestId, method, uri, clientIp, userAgent);

        try {
            chain.doFilter(request, response);
        } finally {
            // Log de salida — siempre se ejecuta, incluso si hay excepción
            long duration = System.currentTimeMillis() - startTime;
            log.info("← OUT | id={} | {} {} | status={} | {}ms",
                    requestId, method, uri, response.getStatus(), duration);
        }
    }

    // Considera proxies y load balancers para obtener la IP real del cliente
    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim(); // Primera IP de la cadena
        }
        return request.getRemoteAddr();
    }
}
