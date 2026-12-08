package ar.edu.utn.frba.dds.front_end_app.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración y fábrica de baldes de Rate Limiting basados en Token Bucket (Bucket4j).
 * Almacena los baldes en memoria asociados a la dirección IP del cliente.
 */
@Configuration
public class RateLimitingConfig {

    private final Map<String, Bucket> generalBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> authBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> heavyBuckets = new ConcurrentHashMap<>();

    /**
     * Límite General de Navegación:
     * - Capacidad máxima: 120 peticiones.
     * - Tasa de recarga: 120 peticiones por minuto (2 peticiones por segundo en modo greedy).
     */
    public Bucket resolveGeneralBucket(String ip) {
        return generalBuckets.computeIfAbsent(ip, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(120, Refill.greedy(120, Duration.ofMinutes(1))))
                .build());
    }

    /**
     * Límite Estricto para Rutas de Autenticación / Login:
     * - Capacidad máxima: 5 intentos.
     * - Tasa de recarga: 5 intentos por minuto (1 intento cada 12 segundos).
     * - Objetivo: Prevenir ataques de fuerza bruta sobre credenciales.
     */
    public Bucket resolveAuthBucket(String ip) {
        return authBuckets.computeIfAbsent(ip, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1))))
                .build());
    }

    /**
     * Límite para Endpoints Pesados (ej: importación masiva de CSV con +10.000 registros):
     * - Capacidad máxima: 1 petición.
     * - Tasa de recarga: 1 petición cada 10 segundos (modo intervalo estricto).
     * - Objetivo: Evitar saturación de CPU, memoria y base de datos.
     */
    public Bucket resolveHeavyBucket(String ip) {
        return heavyBuckets.computeIfAbsent(ip, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(1, Refill.intervally(1, Duration.ofSeconds(10))))
                .build());
    }
}
