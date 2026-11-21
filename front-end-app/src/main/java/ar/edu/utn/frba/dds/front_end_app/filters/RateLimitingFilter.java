package ar.edu.utn.frba.dds.front_end_app.filters;

import ar.edu.utn.frba.dds.front_end_app.config.RateLimitingConfig;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro Servlet de prioridad máxima que aplica limitación de peticiones (Rate Limiting)
 * por dirección IP del cliente utilizando el algoritmo Token Bucket (Bucket4j).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);
    private final RateLimitingConfig rateLimitingConfig;

    public RateLimitingFilter(RateLimitingConfig rateLimitingConfig) {
        this.rateLimitingConfig = rateLimitingConfig;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();


        if (isStaticResource(path)) {
            filterChain.doFilter(request, response);
            return;
        }


        String clientIp = extractClientIp(request);


        Bucket bucket = selectBucketForPath(request, path, clientIp);


        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {

            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } else {

            long waitForRefillSeconds = Math.max(1, (probe.getNanosToWaitForRefill() + 999_999_999L) / 1_000_000_000L);

            log.warn("[RateLimit] Límite de peticiones excedido para IP: {} en ruta: {} ({}). Bloqueo por {} segundos.",
                    clientIp, request.getMethod(), path, waitForRefillSeconds);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value()); // HTTP 429
            response.addHeader("Retry-After", String.valueOf(waitForRefillSeconds));
            response.addHeader("X-Rate-Limit-Remaining", "0");


            String accept = request.getHeader("Accept");
            boolean isHtmlRequest = accept != null && accept.contains("text/html");

            if ("POST".equalsIgnoreCase(request.getMethod()) && path.contains("/login") && isHtmlRequest) {
                response.sendRedirect("/login?ratelimit=true&segundos=" + waitForRefillSeconds);
                return;
            }

            writeRateLimitResponse(response, waitForRefillSeconds);
        }
    }

    private boolean isStaticResource(String path) {
        return path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/img/")
                || path.startsWith("/uploads/")
                || path.startsWith("/webjars/")
                || path.startsWith("/actuator/")
                || path.equals("/favicon.ico");
    }

    private Bucket selectBucketForPath(HttpServletRequest request, String path, String clientIp) {
        
        if ("POST".equalsIgnoreCase(request.getMethod()) && (path.contains("/login") || path.contains("/auth"))) {
            return rateLimitingConfig.resolveAuthBucket(clientIp);
        }
        if (path.contains("/importarDonantesCsv") || path.contains("/cargar-csv")) {
            return rateLimitingConfig.resolveHeavyBucket(clientIp);
        }
        return rateLimitingConfig.resolveGeneralBucket(clientIp);
    }

    private void writeRateLimitResponse(HttpServletResponse response, long retryAfterSeconds)
            throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"error\":\"Demasiadas solicitudes (Rate Limit excedido).\",\"reintentarEnSegundos\":%d}",
                retryAfterSeconds
        ));
    }

    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}
