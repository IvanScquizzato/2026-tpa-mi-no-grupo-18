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
            return Map.of();
        }
        String uri = authServiceUri + "/api/auth/register/batch";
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
            }
            return resultado;
        } catch (Exception e) {
            log.warn("[AuthAdapter] Error al crear lote de usuarios auth: {}", e.getMessage());
            return Map.of();
        }
    }
}
