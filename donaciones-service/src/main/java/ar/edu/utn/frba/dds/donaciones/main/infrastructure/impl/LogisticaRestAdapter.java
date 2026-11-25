package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.messaging.RestApiCallerService;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donaciones.main.services.impl.dto.DonacionAsignadaRequest;
import java.time.LocalDate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@Component
public class LogisticaRestAdapter implements LogisticaClient {
  private final RestApiCallerService restApiCallerService;
  private final String logisticaServiceUri;
  private final int intentosMaximos;
  private final long esperaBaseMs;

  public LogisticaRestAdapter(
      RestApiCallerService restApiCallerService,
      @Value("${services.logistica.url}") String logisticaServiceUri,
      @Value("${donatrack.outbox.logistica.intentos:3}") int intentosMaximos,
      @Value("${donatrack.outbox.logistica.espera-base-ms:1000}") long esperaBaseMs) {
    this.restApiCallerService = restApiCallerService;
    this.logisticaServiceUri = logisticaServiceUri;
    this.intentosMaximos = intentosMaximos;
    this.esperaBaseMs = esperaBaseMs;
  }

  @Override
  public void donacionAsignada(
      Long idDonacion,
      Long idDonante,
      String subcategoriaDonacion,
      Double cantidad,
      LocalDate fechaVencimiento,
      String razonSocialEntidad,
      Long idEntidad,
      Long idEntidadUsuario,
      String direccionEntidad,
      Double latitud,
      Double longitud) {
    String crearDonacionAsignada = "/logistica-service/recepcion/asignacion";
    String uri = this.logisticaServiceUri + crearDonacionAsignada;
    log.info(
        "[Flujo 4] [LogisticaAdapter] Enviando donación asignada a logistica-service: idDonacion={}, idDonante={}, subcat='{}', cantidad={}, entidad='{}', uri={}",
        idDonacion, idDonante, subcategoriaDonacion, cantidad, razonSocialEntidad, uri);

    DonacionAsignadaRequest donacion = new DonacionAsignadaRequest(
        idDonacion,
        idDonante,
        subcategoriaDonacion,
        cantidad,
        fechaVencimiento,
        idEntidad,
        idEntidadUsuario,
        razonSocialEntidad,
        direccionEntidad,
        latitud,
        longitud
    );
    ejecutarConReintentos(() -> restApiCallerService.post(uri, donacion, Void.class));
    log.info(
        "[Flujo 4] [LogisticaAdapter] Donación asignada enviada con éxito a logistica-service: idDonacion={}",
        idDonacion);
  }

  private void ejecutarConReintentos(Runnable llamada) {
    int intento = 0;
    long esperaMs = esperaBaseMs;
    while (true) {
      try {
        llamada.run();
        return;
      } catch (HttpServerErrorException | ResourceAccessException e) {
        intento++;
        if (intento >= intentosMaximos) {
          throw e;
        }
        log.warn(
            "[Flujo 4] [Flujo Resiliencia] [LogisticaAdapter] Error transitorio (intento {}/{}): {}. Reintentando en {} ms.",
            intento, intentosMaximos, e.getMessage(), esperaMs);
        try {
          Thread.sleep(esperaMs);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new RuntimeException("Hilo interrumpido durante el reintento", ie);
        }
        esperaMs *= 2;
      }
    }
  }
}
