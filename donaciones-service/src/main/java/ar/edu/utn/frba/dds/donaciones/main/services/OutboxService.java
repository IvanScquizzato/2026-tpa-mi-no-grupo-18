package ar.edu.utn.frba.dds.donaciones.main.services;

import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.AsignacionPayload;
import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.DonacionActualizadaPayload;
import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.DonacionCreadaPayload;
import ar.edu.utn.frba.dds.donaciones.main.exceptions.ErrorPermanenteDeEntregaException;
import ar.edu.utn.frba.dds.donaciones.main.exceptions.ErrorTransitorioDeEntregaException;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EventoPendienteRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class OutboxService {

  private static final int LONGITUD_MAXIMA_ERROR = 2000;

  private final EventoPendienteRepository eventoPendienteRepository;
  private final ObjectMapper objectMapper;
  private final IncentivosClient incentivosClient;
  private final LogisticaClient logisticaClient;
  private final TransactionTemplate transactionTemplate;
  private final Clock clock;

  public OutboxService(
    EventoPendienteRepository eventoPendienteRepository,
    ObjectMapper objectMapper,
    IncentivosClient incentivosClient,
    LogisticaClient logisticaClient,
    PlatformTransactionManager transactionManager,
    Clock clock
  ) {
    this.eventoPendienteRepository = eventoPendienteRepository;
    this.objectMapper = objectMapper;
    this.incentivosClient = incentivosClient;
    this.logisticaClient = logisticaClient;
    this.clock = clock;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
    this.transactionTemplate.setPropagationBehavior(
      TransactionDefinition.PROPAGATION_REQUIRES_NEW
    );
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public Long encolarDonacionCreada(
    Long idDonacion,
    Long idDonante,
    Double cantidadBienes,
    String nombreSubcategoria,
    String nombreCategoria,
    LocalDate fecha,
    Long idEntidadBeneficiaria
  ) {
    DonacionCreadaPayload payload = new DonacionCreadaPayload(
      idDonacion,
      idDonante,
      cantidadBienes,
      nombreSubcategoria,
      nombreCategoria,
      fecha,
      idEntidadBeneficiaria
    );
    return guardar(
      DestinoEvento.INCENTIVOS,
      TipoEventoOutbox.DONACION_CREADA,
      payload
    );
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public Long encolarDonacionActualizada(
    Long idDonacion,
    String razonSocialEntidadBeneficiaria
  ) {
    return guardar(
      DestinoEvento.INCENTIVOS,
      TipoEventoOutbox.DONACION_ACTUALIZADA,
      new DonacionActualizadaPayload(idDonacion, razonSocialEntidadBeneficiaria)
    );
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public Long encolarAsignacion(AsignacionPayload payload) {
    return guardar(DestinoEvento.LOGISTICA, TipoEventoOutbox.ASIGNACION, payload);
  }

  public void intentar(Long eventoId) {
    transactionTemplate.executeWithoutResult(status -> procesar(eventoId));
  }

  private Long guardar(
    DestinoEvento destino,
    TipoEventoOutbox tipo,
    Object payload
  ) {
    EventoPendiente evento = new EventoPendiente();
    evento.setDestino(destino);
    evento.setTipo(tipo);
    evento.setPayload(serializar(payload));
    evento.setEstado(EstadoEventoPendiente.PENDIENTE);
    evento.setCreadoEn(LocalDateTime.now(clock));

    EventoPendiente guardado = eventoPendienteRepository.save(evento);
    registrarIntentoInmediato(guardado.getId());
    return guardado.getId();
  }

  private void registrarIntentoInmediato(Long eventoId) {
    // Una vez termina la transacción del registro de donaciones y de outbox,
    // se ejecuta
    TransactionSynchronizationManager.registerSynchronization(
      new TransactionSynchronization() {
        @Override
        public void afterCommit() {
          try {
            intentar(eventoId);
          } catch (RuntimeException e) {
            log.warn(
              "[Outbox] No se pudo intentar el evento {}; queda para el dispatcher: {}",
              eventoId,
              e.getMessage()
            );
          }
        }
      }
    );
  }

  private void procesar(Long eventoId) {
    EventoPendiente evento = eventoPendienteRepository
      .findById(eventoId)
      .orElse(null);
    if (
      evento == null || evento.getEstado() != EstadoEventoPendiente.PENDIENTE
    ) {
      return;
    }

    try {
      enviar(evento);
      evento.setEstado(EstadoEventoPendiente.ENTREGADO);
      evento.setUltimoError(null);
      log.info("[Outbox] Evento {} entregado.", eventoId);
    } catch (ErrorPermanenteDeEntregaException e) {
      evento.setEstado(EstadoEventoPendiente.FALLIDO);
      evento.setUltimoError(recortar(e.getMessage()));
      log.error(
        "[Outbox] Evento {} falló de forma permanente: {}",
        eventoId,
        e.getMessage()
      );
    } catch (RuntimeException e) {
      evento.setEstado(EstadoEventoPendiente.PENDIENTE);
      evento.setUltimoError(recortar(e.getMessage()));
      log.warn(
        "[Outbox] Evento {} queda pendiente: {}",
        eventoId,
        e.getMessage()
      );
    }

    eventoPendienteRepository.save(evento);
  }

  private void enviar(EventoPendiente evento) {
    if (evento.getTipo() == null) {
      throw new ErrorPermanenteDeEntregaException(
        "Evento sin tipo: " + evento.getId()
      );
    }

    try {
      switch (evento.getTipo()) {
        case DONACION_CREADA -> enviarDonacionCreada(evento);
        case DONACION_ACTUALIZADA -> enviarDonacionActualizada(evento);
        case ASIGNACION -> enviarAsignacion(evento);
        default -> throw new ErrorPermanenteDeEntregaException(
          "Tipo de evento no soportado: " + evento.getTipo()
        );
      }
    } catch (HttpClientErrorException e) {
      throw new ErrorPermanenteDeEntregaException(
        "Error 4xx al enviar el evento " +
          evento.getId() +
          ": " +
          e.getMessage(),
        e
      );
    } catch (JacksonException e) {
      throw new ErrorPermanenteDeEntregaException(
        "Payload inválido en el evento " + evento.getId(),
        e
      );
    } catch (
      ErrorPermanenteDeEntregaException
      | ErrorTransitorioDeEntregaException e
    ) {
      throw e;
    } catch (RuntimeException e) {
      throw new ErrorTransitorioDeEntregaException(
        "Error transitorio al enviar el evento " +
          evento.getId() +
          ": " +
          e.getMessage(),
        e
      );
    }
  }

  private void enviarDonacionCreada(EventoPendiente evento) {
    DonacionCreadaPayload payload = objectMapper.readValue(
      evento.getPayload(),
      DonacionCreadaPayload.class
    );
    log.debug(
      "[Outbox] Enviando DONACION_CREADA idDonacion={} a incentivos.",
      payload.idDonacion()
    );
    incentivosClient.agregarDonacion(
      payload.idDonacion(),
      payload.idDonante(),
      payload.cantidadBienes(),
      payload.nombreSubcategoria(),
      payload.nombreCategoria(),
      payload.fecha(),
      payload.idEntidadBeneficiaria()
    );
  }

  private void enviarDonacionActualizada(EventoPendiente evento) {
    DonacionActualizadaPayload payload = objectMapper.readValue(
      evento.getPayload(),
      DonacionActualizadaPayload.class
    );
    log.debug(
      "[Outbox] Enviando DONACION_ACTUALIZADA idDonacion={} a incentivos.",
      payload.idDonacion()
    );
    incentivosClient.actualizarDonacion(
      payload.idDonacion(),
      payload.razonSocialEntidadBeneficiaria()
    );
  }

  private void enviarAsignacion(EventoPendiente evento) {
    AsignacionPayload payload = objectMapper.readValue(
      evento.getPayload(),
      AsignacionPayload.class
    );
    log.debug(
      "[Outbox] Enviando ASIGNACION idDonacion={} a logistica.",
      payload.idDonacion()
    );
    logisticaClient.donacionAsignada(
      payload.idDonacion(),
      payload.idDonante(),
      payload.subcategoria(),
      payload.cantidad(),
      payload.fechaVencimiento(),
      payload.razonSocialEntidad(),
      payload.idEntidad(),
      payload.idEntidadUsuario(),
      payload.direccionEntidad(),
      payload.latitud(),
      payload.longitud()
    );
  }

  private String serializar(Object payload) {
    try {
      return objectMapper.writeValueAsString(payload);
    } catch (JacksonException e) {
      throw new IllegalStateException(
        "No se pudo serializar el payload del outbox",
        e
      );
    }
  }

  private String recortar(String mensaje) {
    if (mensaje == null) {
      return null;
    }
    return mensaje.length() <= LONGITUD_MAXIMA_ERROR
      ? mensaje
      : mensaje.substring(0, LONGITUD_MAXIMA_ERROR);
  }
}
