package ar.edu.utn.frba.dds.logistica.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.messaging.RestApiCallerService;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.dtos.CambiarEstadoRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DonacionesRestAdapter implements DonacionesClient {
    private final RestApiCallerService restApiCallerService;
    private final String donacionesServiceUri;

    public DonacionesRestAdapter(RestApiCallerService restApiCallerService, @Value("${services.donaciones.url}") String donacionesServiceUri) {
      this.restApiCallerService = restApiCallerService;
      this.donacionesServiceUri = donacionesServiceUri;
    }

    @Override
    public void actualizarEstado(Long donacionId, String nuevoEstado, String motivo, String autor) {
        String base = this.donacionesServiceUri.endsWith("/donaciones-service")
            ? this.donacionesServiceUri
            : this.donacionesServiceUri + "/donaciones-service";
        String uri = base + "/donaciones/" + donacionId + "/estado";

        CambiarEstadoRequest request = new CambiarEstadoRequest(
            motivo,
            AppClock.now().toLocalDate(),
            nuevoEstado,
            autor
        );
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 5] [DonacionesAdapter] Sincronizando estado de donacionId={} -> {} en donaciones-service (motivo='{}', uri={}).",
                donacionId, nuevoEstado, motivo, uri);
        try {
            restApiCallerService.patch(uri, request, Void.class);
            log.debug("[Flujo 5] [DonacionesAdapter] Estado {} sincronizado en donaciones-service para donacionId={} en {} ms.",
                    nuevoEstado, donacionId, System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.warn("[Flujo 5] [Flujo Resiliencia] [DonacionesAdapter] Error al comunicar cambio de estado {} de donacionId={} a donaciones-service: {}",
                    nuevoEstado, donacionId, e.getMessage());
        }
    }
}
