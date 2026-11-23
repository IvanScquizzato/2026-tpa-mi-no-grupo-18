package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logistica.main.events.EntregaEventPublisher;
import ar.edu.utn.frba.dds.logistica.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.DonacionEnEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import ar.edu.utn.frba.dds.logistica.main.services.EntregaService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EntregaServiceImpl implements EntregaService {
    private final EntregaRepository repository;
    private final DonacionesClient donacionesClient;
    private final IncentivosClient incentivosClient;
    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadRepository;
    private final EntregaEventPublisher entregaEventPublisher;
    private final CamionService camionService;
    public EntregaServiceImpl(EntregaRepository repository,
                              DonacionesClient donacionesClient,
                              IncentivosClient incentivosClient,
                              DonacionRepository donacionRepository,
                              EntidadBeneficiariaRepository entidadRepository,
                              EntregaEventPublisher entregaEventPublisher, CamionService camionService) {
        this.repository = repository;
        this.donacionesClient = donacionesClient;
        this.incentivosClient = incentivosClient;
        this.donacionRepository = donacionRepository;
        this.entidadRepository = entidadRepository;
        this.entregaEventPublisher = entregaEventPublisher;
        this.camionService = camionService;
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
        String flujoTag = nuevoTipo == TipoDeEstadoEntrega.EXITOSA ? "[Flujo 6]"
                : (nuevoTipo == TipoDeEstadoEntrega.NO_RECIBIDA
                        || nuevoTipo == TipoDeEstadoEntrega.EN_DEPOSITO
                        || nuevoTipo == TipoDeEstadoEntrega.CANCELADA ? "[Flujo Error 3]" : "[Flujo 5]");
        log.info("{} Entrega #{} (entidad='{}', donaciones={}) actualizada a estado {} (motivo='{}').",
                flujoTag, entrega.getId(), entrega.getRazonSocialEntidadBeneficiaria(),
                entrega.getDonacionesAEntregar() != null ? entrega.getDonacionesAEntregar().size() : 0,
                nuevoTipo, request.observaciones());

        procesarAccionesPorCambioDeEstado(entrega, nuevoTipo, request);

        repository.guardar(entrega);
        //camionService.cambiarEstadoSiTerminoRuta(camionService.getCamionDeEntrega(entrega));
        return mapearEntrega(entrega);
    }

    private void procesarAccionesPorCambioDeEstado(Entrega entrega, TipoDeEstadoEntrega nuevoTipo,
            ActualizarEstadoEntregaRequest request) {
        if (nuevoTipo == TipoDeEstadoEntrega.EXITOSA) {
            log.info("[Flujo 6] Procesando entrega EXITOSA #{}: marcando recepción por entidad '{}', publicando evento RabbitMQ y sincronizando {} donación(es).",
                    entrega.getId(), entrega.getRazonSocialEntidadBeneficiaria(), entrega.getDonacionesAEntregar().size());
            entrega.setFueRecibidoPorLaEntidad(true);
            asegurarRazonSocialEntidad(entrega);
            entregaEventPublisher.publicarEntregaExitosa(entrega);
            entrega.getDonacionesAEntregar().forEach(donacionEnEntrega -> {
                log.debug("[Flujo 6] Sincronizando donacionId={} como ENTREGADA en donaciones-service, DB local de logística e incentivos-service.",
                        donacionEnEntrega.getId());
                donacionesClient.actualizarEstado(donacionEnEntrega.getId(), "ENTREGADA",
                        "Entrega exitosa en logística", "Sistema Logistica");

                donacionRepository.findById(donacionEnEntrega.getId()).ifPresent(donacion -> {
                    donacion.cambiarEstado(TipoDeEstadoDonacion.ENTREGADA);
                    donacionRepository.guardar(donacion);

                    String nombreEntidad = "";
                    if (donacion.getEntidadId() != null) {
                        nombreEntidad = entidadRepository.findById(donacion.getEntidadId())
                                .map(EntidadBeneficiaria::getRazonSocial)
                                .orElse("Entidad Desconocida");
                    }
                    incentivosClient.donacionRecibida(donacion.getId(), nombreEntidad);
                });
            });
        } else if (nuevoTipo == TipoDeEstadoEntrega.NO_RECIBIDA || nuevoTipo == TipoDeEstadoEntrega.CANCELADA) {
            asegurarRazonSocialEntidad(entrega);
            log.info("[Flujo Error 3] Procesando entrega {} #{}: publicando evento RabbitMQ, actualizando {} donación(es) a ENTREGA_FALLIDA y limpiando estado local (motivo='{}').",
                    nuevoTipo, entrega.getId(), entrega.getDonacionesAEntregar().size(), request.observaciones());
            entregaEventPublisher.publicarEntregaNoSatisfactoria(entrega, request.observaciones());
            // notificar a Donaciones que hubo un fallo
            entrega.getDonacionesAEntregar().forEach(donacion -> {
                log.debug("[Flujo Error 3] Marcando donacionId={} como ENTREGA_FALLIDA en donaciones-service y limpiando asignación local en logística.",
                        donacion.getId());
                donacionesClient.actualizarEstado(donacion.getId(), "ENTREGA_FALLIDA", request.observaciones(),
                        "Sistema Logistica");

                // LIMPIEZA LOCAL EN LOGISTICA
                donacionRepository.findById(donacion.getId()).ifPresent(dLocal -> {
                    // quitar de la lista de la entidad en logistica
                    if (dLocal.getEntidadId() != null) {
                        entidadRepository.findById(dLocal.getEntidadId()).ifPresent(entidad -> {
                            entidad.removerDonacionAsignada(dLocal.getId());
                            entidadRepository.guardar(entidad);
                        });
                    }
                    // Eliminar la donación local para que quede lista para una futura re-asignación desde cero
                    donacionRepository.eliminar(dLocal.getId());
                    log.debug("[Flujo Error 3] DonacionId={} removida de logística para permitir futura re-planificación tras retorno al depósito.",
                            dLocal.getId());
                });
            });
        } else if (nuevoTipo == TipoDeEstadoEntrega.EN_DEPOSITO) {
            log.info("[Flujo Error 3] Entrega #{} marcada EN_DEPOSITO: limpiando {} donación(es) locales para permitir reingreso manual al depósito.",
                    entrega.getId(), entrega.getDonacionesAEntregar().size());
            // La donación permanece en ENTREGA_FALLIDA en donaciones-service hasta que el Administrador la reingrese manualmente al depósito
            entrega.getDonacionesAEntregar().forEach(donacion -> {
                // LIMPIEZA LOCAL EN LOGISTICA
                donacionRepository.findById(donacion.getId()).ifPresent(dLocal -> {
                    // eliminar la donación de mi servicio para evitar duplicados en futuras
                    // asignaciones
                    donacionRepository.eliminar(dLocal.getId());
                });
            });
        } else if (nuevoTipo == TipoDeEstadoEntrega.EN_CAMINO) {
            log.info("[Flujo 5] Entrega #{} en camino: sincronizando {} donación(es) a estado EN_TRASLADO en donaciones-service.",
                    entrega.getId(), entrega.getDonacionesAEntregar().size());
            entrega.getDonacionesAEntregar().forEach(donacion -> {
                donacionesClient.actualizarEstado(donacion.getId(), "EN_TRASLADO", request.observaciones(),
                        "Sistema Logistica");

            });
        } else if (nuevoTipo == TipoDeEstadoEntrega.PENDIENTE) {
            log.info("[Flujo 5] Entrega #{} vuelta a PENDIENTE: sincronizando {} donación(es) a estado LISTA_PARA_ENTREGAR en donaciones-service.",
                    entrega.getId(), entrega.getDonacionesAEntregar().size());
            entrega.getDonacionesAEntregar().forEach(donacion -> {
                donacionesClient.actualizarEstado(donacion.getId(), "LISTA_PARA_ENTREGAR", request.observaciones(),
                        "Sistema Logistica");
            });
        }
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
}
