package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.outbox.EstadoDonacionPayload;
import ar.edu.utn.frba.dds.logistica.main.events.EntregaEventPublisher;
import ar.edu.utn.frba.dds.logistica.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.DonacionEnEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import ar.edu.utn.frba.dds.logistica.main.services.EntregaService;
import ar.edu.utn.frba.dds.logistica.main.services.OutboxService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EntregaServiceImpl implements EntregaService {
    private final EntregaRepository repository;
    private final IncentivosClient incentivosClient;
    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadRepository;
    private final EntregaEventPublisher entregaEventPublisher;
    private final CamionService camionService;
    private final OutboxService outboxService;

    public EntregaServiceImpl(EntregaRepository repository,
                              IncentivosClient incentivosClient,
                              DonacionRepository donacionRepository,
                              EntidadBeneficiariaRepository entidadRepository,
                              EntregaEventPublisher entregaEventPublisher,
                              CamionService camionService,
                              OutboxService outboxService) {
        this.repository = repository;
        this.incentivosClient = incentivosClient;
        this.donacionRepository = donacionRepository;
        this.entidadRepository = entidadRepository;
        this.entregaEventPublisher = entregaEventPublisher;
        this.camionService = camionService;
        this.outboxService = outboxService;
    }

    @Override
    public List<EntregaResponse> listarPendientes() {
        return repository.findPendientes().stream().map(this::mapearEntrega).collect(Collectors.toList());
    }

    @Override
    public EntregaResponse buscarPorId(Long id) {
        return repository.findById(id).map(this::mapearEntrega)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega no encontrada con ID: " + id));
    }

    @Override
    public EntregaResponse actualizarEstado(Long id, ActualizarEstadoEntregaRequest request) {
        Entrega entrega = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[Flujo 5] Entrega no encontrada al actualizar estado: entregaId={}.", id);
                    return new ResourceNotFoundException("Entrega no encontrada con ID: " + id);
                });

        TipoDeEstadoEntrega nuevoTipo = TipoDeEstadoEntrega.valueOf(request.nuevoEstado().toUpperCase());
        LocalDate fecha = request.fecha() != null ? request.fecha() : AppClock.now().toLocalDate();

        EstadoEntrega nuevoEstado = new EstadoEntrega(request.observaciones(), fecha, nuevoTipo);
        entrega.agregarEstado(nuevoEstado);
        String flujoTag = flujoTag(nuevoTipo);
        log.info("{} Entrega #{} (entidad='{}', donaciones={}) actualizada a estado {} (motivo='{}').",
                flujoTag, entrega.getId(), entrega.getRazonSocialEntidadBeneficiaria(),
                entrega.getDonacionesAEntregar() != null ? entrega.getDonacionesAEntregar().size() : 0,
                nuevoTipo, request.observaciones());

        asegurarRazonSocialEntidad(entrega);

        List<String> eventoIds = new ArrayList<>();
        List<DonacionRecibida> donacionesRecibidas = new ArrayList<>();
        procesarAccionesPorCambioDeEstado(entrega, nuevoTipo, request, fecha, eventoIds, donacionesRecibidas);

        // La Entrega se guarda en su propia transacción, sin evento. Sus
        // donaciones se replican con los eventos anteriores.
        outboxService.ejecutarEnTransaccion(session -> repository.guardar(entrega, session));

        for (String eventoId : eventoIds) {
            try {
                outboxService.intentar(eventoId);
            } catch (RuntimeException e) {
                log.error("[Outbox] No se pudo intentar el evento {}; queda para el dispatcher: {}",
                        eventoId, e.getMessage());
            }
        }

        if (nuevoTipo == TipoDeEstadoEntrega.EXITOSA) {
            entregaEventPublisher.publicarEntregaExitosa(entrega);
            for (DonacionRecibida donacion : donacionesRecibidas) {
                incentivosClient.donacionRecibida(donacion.id(), donacion.nombreEntidad());
            }
        } else if (nuevoTipo == TipoDeEstadoEntrega.NO_RECIBIDA
                || nuevoTipo == TipoDeEstadoEntrega.CANCELADA) {
            entregaEventPublisher.publicarEntregaNoSatisfactoria(
                    entrega, request.observaciones());
        }

        return mapearEntrega(entrega);
    }

    private void procesarAccionesPorCambioDeEstado(
            Entrega entrega,
            TipoDeEstadoEntrega nuevoTipo,
            ActualizarEstadoEntregaRequest request,
            LocalDate fecha,
            List<String> eventoIds,
            List<DonacionRecibida> donacionesRecibidas) {
        switch (nuevoTipo) {
            case EXITOSA -> procesarExitosa(entrega, fecha, eventoIds, donacionesRecibidas);
            case NO_RECIBIDA, CANCELADA -> procesarNoSatisfactoria(
                    entrega, request, fecha, eventoIds);
            case EN_DEPOSITO -> procesarEnDeposito(entrega);
            case EN_CAMINO -> encolarEstado(
                    entrega, "EN_TRASLADO", request, fecha, eventoIds);
            case PENDIENTE -> encolarEstado(
                    entrega, "LISTA_PARA_ENTREGAR", request, fecha, eventoIds);
        }
    }

    private void procesarExitosa(
            Entrega entrega,
            LocalDate fecha,
            List<String> eventoIds,
            List<DonacionRecibida> donacionesRecibidas) {
        log.info("[Flujo 6] Procesando entrega EXITOSA #{}: marcando recepción por entidad '{}' y encolando {} donación(es).",
                entrega.getId(), entrega.getRazonSocialEntidadBeneficiaria(),
                entrega.getDonacionesAEntregar().size());
        entrega.setFueRecibidoPorLaEntidad(true);

        for (DonacionEnEntrega donacionEnEntrega : entrega.getDonacionesAEntregar()) {
            Donacion donacion = donacionRepository.findById(donacionEnEntrega.getId())
                    .orElse(null);
            if (donacion == null) {
                log.warn("[Flujo 6] DonacionId={} no existe localmente; se omite la actualización local.",
                        donacionEnEntrega.getId());
                continue;
            }

            donacion.cambiarEstado(TipoDeEstadoDonacion.ENTREGADA);
            String eventoId = outboxService.guardarConEvento(
                    session -> donacionRepository.guardar(donacion, session),
                    DestinoEvento.DONACIONES,
                    TipoEventoOutbox.ESTADO,
                    payload(donacion.getId(), "ENTREGADA",
                            "Entrega exitosa en logística", fecha));
            eventoIds.add(eventoId);
            donacionesRecibidas.add(new DonacionRecibida(
                    donacion.getId(), nombreEntidad(donacion)));
        }
    }

    private void procesarNoSatisfactoria(
            Entrega entrega,
            ActualizarEstadoEntregaRequest request,
            LocalDate fecha,
            List<String> eventoIds) {
        log.info("[Flujo Error 3] Procesando entrega #{}: encolando {} donación(es) como ENTREGA_FALLIDA y limpiando estado local (motivo='{}').",
                entrega.getId(), entrega.getDonacionesAEntregar().size(), request.observaciones());

        for (DonacionEnEntrega donacionEnEntrega : entrega.getDonacionesAEntregar()) {
            Donacion donacion = donacionRepository.findById(donacionEnEntrega.getId())
                    .orElse(null);
            if (donacion == null) {
                eventoIds.add(outboxService.guardarConEvento(
                        session -> { },
                        DestinoEvento.DONACIONES,
                        TipoEventoOutbox.ESTADO,
                        payload(donacionEnEntrega.getId(), "ENTREGA_FALLIDA",
                                request.observaciones(), fecha)));
                continue;
            }

            Long donacionId = donacion.getId();
            Long entidadId = donacion.getEntidadId();
            String eventoId = outboxService.guardarConEvento(
                    session -> {
                        if (entidadId != null) {
                            entidadRepository.findById(entidadId, session).ifPresent(entidad -> {
                                entidad.removerDonacionAsignada(donacionId);
                                entidadRepository.guardar(entidad, session);
                            });
                        }
                        donacionRepository.eliminar(donacionId, session);
                    },
                    DestinoEvento.DONACIONES,
                    TipoEventoOutbox.ESTADO,
                    payload(donacionId, "ENTREGA_FALLIDA",
                            request.observaciones(), fecha));
            eventoIds.add(eventoId);
            log.debug("[Flujo Error 3] DonacionId={} removida de logística para permitir futura re-planificación.",
                    donacionId);
        }
    }

    private void procesarEnDeposito(Entrega entrega) {
        log.info("[Flujo Error 3] Entrega #{} marcada EN_DEPOSITO: limpiando {} donación(es) locales.",
                entrega.getId(), entrega.getDonacionesAEntregar().size());
        for (DonacionEnEntrega donacionEnEntrega : entrega.getDonacionesAEntregar()) {
            Donacion donacion = donacionRepository.findById(donacionEnEntrega.getId())
                    .orElse(null);
            if (donacion != null) {
                outboxService.ejecutarEnTransaccion(
                        session -> donacionRepository.eliminar(donacion.getId(), session));
            }
        }
    }

    private void encolarEstado(
            Entrega entrega,
            String estado,
            ActualizarEstadoEntregaRequest request,
            LocalDate fecha,
            List<String> eventoIds) {
        log.info("[Flujo 5] Entrega #{}: encolando {} donación(es) a estado {} en donaciones-service.",
                entrega.getId(), entrega.getDonacionesAEntregar().size(), estado);
        for (DonacionEnEntrega donacion : entrega.getDonacionesAEntregar()) {
            eventoIds.add(outboxService.guardarConEvento(
                    session -> { },
                    DestinoEvento.DONACIONES,
                    TipoEventoOutbox.ESTADO,
                    payload(donacion.getId(), estado, request.observaciones(), fecha)));
        }
    }

    private EstadoDonacionPayload payload(
            Long donacionId,
            String estado,
            String motivo,
            LocalDate fecha) {
        return new EstadoDonacionPayload(
                donacionId, estado, motivo, "Sistema Logistica", fecha);
    }

    private String nombreEntidad(Donacion donacion) {
        if (donacion.getEntidadId() == null) {
            return "";
        }
        return entidadRepository.findById(donacion.getEntidadId())
                .map(EntidadBeneficiaria::getRazonSocial)
                .orElse("Entidad Desconocida");
    }

    private String flujoTag(TipoDeEstadoEntrega nuevoTipo) {
        return nuevoTipo == TipoDeEstadoEntrega.EXITOSA ? "[Flujo 6]"
                : (nuevoTipo == TipoDeEstadoEntrega.NO_RECIBIDA
                        || nuevoTipo == TipoDeEstadoEntrega.EN_DEPOSITO
                        || nuevoTipo == TipoDeEstadoEntrega.CANCELADA
                        ? "[Flujo Error 3]" : "[Flujo 5]");
    }

    private void asegurarRazonSocialEntidad(Entrega entrega) {
        if ((entrega.getRazonSocialEntidadBeneficiaria() == null || entrega.getRazonSocialEntidadBeneficiaria().isBlank())
                && entrega.getDonacionesAEntregar() != null && !entrega.getDonacionesAEntregar().isEmpty()) {
            entrega.getDonacionesAEntregar().stream()
                    .map(d -> donacionRepository.findById(d.getId()).orElse(null))
                    .filter(Objects::nonNull)
                    .map(Donacion::getEntidadId)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .flatMap(entidadRepository::findById)
                    .ifPresent(ent -> entrega.setRazonSocialEntidadBeneficiaria(ent.getRazonSocial()));
        }
    }

    private EntregaResponse mapearEntrega(Entrega entrega) {
        String ultimoEstado = entrega.getEstadosEntrega().isEmpty() ? "SIN_ESTADO"
                : entrega.getEstadosEntrega().getLast().getTipoEstadoEntrega().toString();

        List<Long> donacionesIds = entrega.getDonacionesAEntregar().stream()
                .map(DonacionEnEntrega::getId).collect(Collectors.toList());

        return new EntregaResponse(
                entrega.getId(),
                entrega.getDireccionEntidad(),
                entrega.getLatitud(),
                entrega.getLongitud(),
                entrega.getFueRecibidoPorLaEntidad(),
                ultimoEstado,
                donacionesIds);
    }

    private record DonacionRecibida(Long id, String nombreEntidad) {}
}
