package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.messaging.RestApiCallerService;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.AuthClient;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuthRestAdapter implements AuthClient {

    private final String authServiceUri;
    private final RestApiCallerService restApiCallerService;
    public AuthRestAdapter(
        @Value("${services.autenticacion.url:http://autenticacion-service:8084}") String authServiceUri, RestApiCallerService restApiCallerService) {
        this.authServiceUri = authServiceUri;
        this.restApiCallerService = restApiCallerService;
    }

    @Override
    public Long registrarUsuario(String username, String password, String nombreCompleto, String rol) {
        String uri = authServiceUri + "/api/auth/register";

        String usernameToTry = username;
        for (int intento = 0; intento < 3; intento++) {
            try {
                Map<String, String> body = Map.of(
                        "username", usernameToTry,
                        "password", password,
                        "nombreCompleto", nombreCompleto != null ? nombreCompleto : usernameToTry,
                        "rol", rol
                );
                Map response = restApiCallerService.post(uri, body, Map.class);
                if (response != null && response.get("id") != null) {
                    Long id = ((Number) response.get("id")).longValue();
                    return id;
                }
            } catch (Exception e) {
                log.debug("[AuthAdapter] Intento en {} para {} falló: {}", uri, usernameToTry, e.getMessage());
            }
            usernameToTry = username + "_" + (intento + 1);
        }

        log.warn("[AuthAdapter] No se pudo crear usuario auth para {}", username);
        return null;
    }

    @Override
    public Map<String, Long> registrarUsuariosBatch(List<Map<String, String>> usuarios) {
        if (usuarios == null || usuarios.isEmpty()) {
            log.debug("[Flujo 1] [AuthAdapter] Lote de usuarios vacío; no se realiza llamada a autenticacion-service.");
            return Map.of();
        }
        String uri = authServiceUri + "/api/auth/register/batch";
        long inicioMs = System.currentTimeMillis();
        log.debug("[Flujo 1] [AuthAdapter] Enviando lote de {} usuarios a {}.", usuarios.size(), uri);
        try {
            List<?> response = restApiCallerService.post(uri, usuarios, List.class);
            Map<String, Long> resultado = new HashMap<>();
            if (response != null) {
                for (Object item : response) {
                    if (item instanceof Map<?, ?> map) {
                        String user = (String) map.get("username");
                        Number id = (Number) map.get("id");
                        if (user != null && id != null) {
                            resultado.put(user, id.longValue());
                        }
                    }
                }
            } else {
                log.warn("[Flujo 1] [AuthAdapter] Respuesta nula desde {} para lote de {} usuarios.", uri, usuarios.size());
            }
            long duracionMs = System.currentTimeMillis() - inicioMs;
            if (resultado.size() < usuarios.size()) {
                log.warn("[Flujo 1] [AuthAdapter] Respuesta incompleta desde {}: {}/{} usuarios con ID en {} ms.",
                    uri, resultado.size(), usuarios.size(), duracionMs);
            } else {
                log.debug("[Flujo 1] [AuthAdapter] Lote resuelto por autenticacion-service: {}/{} usuarios en {} ms.",
                    resultado.size(), usuarios.size(), duracionMs);
            }
            return resultado;
        } catch (Exception e) {
            long duracionMs = System.currentTimeMillis() - inicioMs;
            log.error("[Flujo 1] [Flujo Resiliencia] [AuthAdapter] Error al crear lote de {} usuarios en {} ({} ms): {}. Continuando sin credenciales para este lote.",
                usuarios.size(), uri, duracionMs, e.getMessage(), e);
            return Map.of();
        }
    }
}
