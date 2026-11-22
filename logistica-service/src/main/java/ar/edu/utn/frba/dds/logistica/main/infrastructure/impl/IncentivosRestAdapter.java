package ar.edu.utn.frba.dds.logistica.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.messaging.RestApiCallerService;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.IncentivosClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class IncentivosRestAdapter implements IncentivosClient {
  private final RestApiCallerService restApiCallerService;
  private final String donacionesServiceUri;

  public IncentivosRestAdapter(RestApiCallerService restApiCallerService, @Value("${services.incentivos.url}") String donacionesServiceUri) {
    this.restApiCallerService = restApiCallerService;
    this.donacionesServiceUri = donacionesServiceUri;
  }

  @Override
  public void donacionRecibida(Long id, String nombreDeLaEntidad){
    long inicioMs = System.currentTimeMillis();
    String path = "/donacion/" + id + "?nombreDeLaEntidad=" + nombreDeLaEntidad;
    String uri = this.donacionesServiceUri + path;
    log.info("[Flujo 6] [IncentivosAdapter] Notificando recepción de donacionId={} (entidad='{}') a incentivos-service: uri={}",
        id, nombreDeLaEntidad, uri);
    try {
      restApiCallerService.put(uri, null);
      log.debug("[Flujo 6] [IncentivosAdapter] Recepción de donacionId={} confirmada por incentivos-service en {} ms.",
          id, System.currentTimeMillis() - inicioMs);
    } catch (Exception e) {
      log.warn("[Flujo 6] [Flujo Resiliencia] [IncentivosAdapter] Servicio dependiente incentivos-service no responde al notificar donacionId={} ({} ms). Degradación funcional aplicada: {}",
          id, System.currentTimeMillis() - inicioMs, e.getMessage());
    }
  }
}
