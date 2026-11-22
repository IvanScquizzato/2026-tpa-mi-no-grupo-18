package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.PollingRoutingResult;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.UnassignedDelivery;
import ar.edu.utn.frba.dds.logistica.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.OptimizadorRutasAdapter;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.DeliveryYDonaciones;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Parada;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.PlanificadorDeRutasDeEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.PlanificadorRutasRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.PlanificadorDeRutasService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PlanificadorDeRutasServiceImpl implements PlanificadorDeRutasService {
    private final CamionRepository camionRepository;
    private final PlanificadorRutasRepository planificadorRutasRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonacionRepository donacionRepository;
    private final EntregaRepository entregaRepository;
    private final RutaRepository rutaRepository;
    private final DonacionesClient donacionesClient;
    @Getter
    private final PlanificadorDeRutasDeEntrega planificadorDominio;
    private final String warehouseAddress;
    private final Double warehouseLatitude;
    private final Double warehouseLongitude;
    private final Integer horarioComienzo;
    private final Integer horarioFin;

    @org.springframework.beans.factory.annotation.Autowired
    public PlanificadorDeRutasServiceImpl(
            CamionRepository camionRepository,
            PlanificadorRutasRepository planificadorRutasRepository,
            EntidadBeneficiariaRepository entidadBeneficiariaRepository,
            DonacionRepository donacionRepository,
            EntregaRepository entregaRepository,
            RutaRepository rutaRepository,
            DonacionesClient donacionesClient,
            OptimizadorRutasAdapter optimizadorRutasAdapter,
            @Value("${warehouse.address}") String warehouseAddress,
            @Value("${warehouse.latitude}") Double warehouseLatitude,
            @Value("${warehouse.longitude}") Double warehouseLongitude,
            @Value("${horario.comienzo}") Integer horarioComienzo,
            @Value("${horario.fin}") Integer horarioFin) {
        this.planificadorRutasRepository = planificadorRutasRepository;
        this.camionRepository = camionRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donacionRepository = donacionRepository;
        this.entregaRepository = entregaRepository;
        this.rutaRepository = rutaRepository;
        this.donacionesClient = donacionesClient;
        this.planificadorDominio = new PlanificadorDeRutasDeEntrega(optimizadorRutasAdapter, 100);
        this.warehouseAddress = warehouseAddress;
        this.warehouseLatitude = warehouseLatitude;
        this.warehouseLongitude = warehouseLongitude;
        this.horarioComienzo = horarioComienzo;
        this.horarioFin = horarioFin;
    }

    public PlanificadorDeRutasServiceImpl(
            CamionRepository camionRepository,
            PlanificadorRutasRepository planificadorRutasRepository,
            EntidadBeneficiariaRepository entidadBeneficiariaRepository,
            DonacionRepository donacionRepository,
            EntregaRepository entregaRepository,
            RutaRepository rutaRepository,
            OptimizadorRutasAdapter optimizadorRutasAdapter,
            String warehouseAddress,
            Double warehouseLatitude,
            Double warehouseLongitude,
            Integer horarioComienzo,
            Integer horarioFin) {
        this(camionRepository, planificadorRutasRepository, entidadBeneficiariaRepository,
                donacionRepository, entregaRepository, rutaRepository, null,
                optimizadorRutasAdapter, warehouseAddress, warehouseLatitude, warehouseLongitude,
                horarioComienzo, horarioFin);
    }

    public void setMaximoPorLote(int maximoPorLote) {
        this.planificadorDominio.setMaximoPorLote(maximoPorLote);
    }

    @Override
    @Async
    public void procesarRutas(RoutingResult rutas) {
        long inicioMs = System.currentTimeMillis();
        PlanificadorRutaRequest planificadorRutaRequest = planificadorRutasRepository.findById(rutas.request_id())
                .orElse(null);
        if (planificadorRutaRequest == null) {
            log.warn("[Flujo 5] Resultado de routing descartado: no existe PlanificadorRutaRequest para requestId={}.",
                    rutas.request_id());
            return;
        }
        List<DeliveryYDonaciones> deliveriesYDonaciones = planificadorRutaRequest.getDeliveriesYDonaciones();
        int totalRutas = rutas.data() != null && rutas.data().routes() != null ? rutas.data().routes().size() : 0;
        int totalNoAsignados = rutas.data() != null && rutas.data().unassignedDeliveries() != null ? rutas.data().unassignedDeliveries().size() : 0;
        log.info("[Flujo 5] Procesando resultado del optimizador de rutas: requestId={}, rutasGeneradas={}, entregasNoAsignadas={}.",
                rutas.request_id(), totalRutas, totalNoAsignados);

        rutas.data().routes().forEach(route -> {
            List<Parada> paradas = new ArrayList<>();

            route.stops().forEach(stop -> {
                DeliveryYDonaciones deliveryActual = deliveriesYDonaciones.stream()
                        .filter(d -> Objects.equals(d.getDelivery().deliveryCode(), stop.deliveryCode()))
                        .findFirst().orElse(null);

                if (deliveryActual != null) {
                    String razonSocial = (entidadBeneficiariaRepository.findById(deliveryActual.getDonaciones().getFirst().getEntidadId()).orElseThrow(() -> new ResourceNotFoundException("No se encontró la entidad de la parada"))).getRazonSocial();
                    Entrega entrega = planificadorDominio.crearEntrega(deliveryActual.getDelivery(),
                            deliveryActual.getDonaciones(), razonSocial);
                    entrega.agregarEstado(new EstadoEntrega("Asignada a ruta", AppClock.now().toLocalDate(), TipoDeEstadoEntrega.PENDIENTE));
                    entregaRepository.guardar(entrega);

                    Parada parada = planificadorDominio.crearParada(stop, entrega);
                    parada.setId((long) stop.stopNumber());
                    paradas.add(parada);

                    // Marcamos las donaciones de la entrega como asignadas a ruta
                    if (deliveryActual.getDonaciones() != null) {
                        deliveryActual.getDonaciones().forEach(d -> {
                            Donacion donacionDb = donacionRepository.findById(d.getId()).orElse(d);
                            donacionDb.cambiarEstado(TipoDeEstadoDonacion.ASIGNADA_A_RUTA);
                            donacionRepository.guardar(donacionDb);
                            d.cambiarEstado(TipoDeEstadoDonacion.ASIGNADA_A_RUTA);
                            try {
                                if (donacionesClient != null) {
                                    log.debug("[Flujo 5] Sincronizando estado LISTA_PARA_ENTREGAR en donaciones-service para donacionId={}.", d.getId());
                                    donacionesClient.actualizarEstado(d.getId(), "LISTA_PARA_ENTREGAR", "Asignada a ruta de entrega", "Sistema Logistica");
                                }
                            } catch (Exception e) {
                                log.warn("[Flujo 5] [Flujo Resiliencia] No se pudo sincronizar estado LISTA_PARA_ENTREGAR en donaciones-service para donacionId={}: {}",
                                        d.getId(), e.getMessage());
                            }
                        });
                    }
                }
            });

            Ruta ruta = planificadorDominio.crearRuta(route, paradas);
            rutaRepository.guardar(ruta);

            camionRepository.findById(route.truckId()).ifPresent(c -> {
                c.agregarRuta(ruta);
                camionRepository.guardar(c);
                log.info("[Flujo 5] Ruta #{} asignada al camión {} (patente='{}'): {} parada(s), distancia={} km. Donaciones en estado LISTA_PARA_ENTREGAR.",
                        ruta.getId(), route.truckId(), c.getPatente(), paradas.size(), ruta.getDistanciaARecorrer());
            });
        });

        tratarNoAsignados(rutas.data().unassignedDeliveries(), deliveriesYDonaciones);
        planificadorRutasRepository.eliminar(rutas.request_id());

        log.info("[Flujo 5] Procesamiento de rutas completado para requestId={} en {} ms.",
                rutas.request_id(), System.currentTimeMillis() - inicioMs);
    }

    private void tratarNoAsignados(List<UnassignedDelivery> noAsignados,
            List<DeliveryYDonaciones> deliveriesYDonaciones) {
        if (noAsignados == null)
            return;
        if (!noAsignados.isEmpty()) {
            log.warn("[Flujo 5] {} entrega(s) no pudieron ser asignadas por el optimizador; se reencolan en estado LISTA_PARA_PLANIFICAR.",
                    noAsignados.size());
        }
        noAsignados.forEach(deliverySinAsignar -> {
            deliveriesYDonaciones.stream()
                    .filter(delivery -> Objects.equals(delivery.getDelivery().deliveryCode(),
                            deliverySinAsignar.deliveryCode()))
                    .findFirst()
                    .ifPresent(deliveryYDonaciones -> {
                        log.debug("[Flujo 5] Reencolando deliveryCode='{}' ({} donaciones) para próxima planificación.",
                                deliverySinAsignar.deliveryCode(), deliveryYDonaciones.getDonaciones().size());
                        pasarPedirRutaATrue(deliveryYDonaciones.getDonaciones());
                    });
        });
    }

    @Override
    public void tratarPedidosNoRecibidos() {
        List<PlanificadorRutaRequest> pendientes = planificadorRutasRepository.findAll();
        if (pendientes.isEmpty()) {
            return;
        }
        log.debug("[Flujo 5] Consultando estado (polling) de {} solicitud(es) de optimización de rutas pendientes.", pendientes.size());
        pendientes.forEach(p -> {
            PollingRoutingResult result = planificadorDominio.consultarEstado(p.getRequestId());
            if (result != null) {
                log.debug("[Flujo 5] Estado de planificación para requestId={}: {}", p.getRequestId(), result.status());
                if ("COMPLETED".equals(result.status())) {
                    log.info("[Flujo 5] Optimización de rutas COMPLETADA (polling) para requestId={}. Iniciando procesamiento de rutas...", p.getRequestId());
                    this.procesarRutas(this.toDtoRoutingResult(result, p.getRequestId()));
                } else if ("FAILED".equals(result.status())) {
                    String errorMsg = result.error() != null ? result.error().message() : "Sin detalle";
                    log.error("[Flujo 5] La planificación de rutas falló para requestId={}: {}. Reencolando donaciones.", p.getRequestId(), errorMsg);
                    p.getDeliveriesYDonaciones().forEach(d -> pasarPedirRutaATrue(d.getDonaciones()));
                    planificadorRutasRepository.eliminar(p.getRequestId());
                }
            }
        });
    }

    private void pasarPedirRutaATrue(List<Donacion> donaciones) {
        donaciones.forEach(donacion -> {
            donacion.cambiarEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
            donacionRepository.guardar(donacion);
        });
    }

    private RoutingResult toDtoRoutingResult(PollingRoutingResult result, String requestId) {
        return new RoutingResult(
                null,
                "routing-completed",
                requestId,
                LocalDateTime.now(),
                result.result());
    }

    @Override
    public void generarRutas() {
        List<Donacion> todasLasDonaciones = donacionRepository.findAll();
        boolean hayPendientesDePesaje = todasLasDonaciones.stream()
                .anyMatch(d -> d.getEstado() == TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);
        List<Donacion> donacionesListas = todasLasDonaciones.stream()
                .filter(Donacion::estaListaParaPlanificar)
                .toList();

        // Esperar a que las donaciones asignadas hayan sido pesadas
        if (hayPendientesDePesaje || donacionesListas.isEmpty()) {
            log.debug("[Flujo 5] Planificación postergada: pendientesDePesaje={}, donacionesListasParaPlanificar={}.",
                    hayPendientesDePesaje, donacionesListas.size());
            return;
        }

        // Filtrar únicamente camiones que estén en el depósito y no tengan una ruta activa sin finalizar
        List<Camion> camionesDisponibles = camionRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getEstaEnDeposito()))
                .filter(c -> !c.tieneRutaActiva())
                .sorted((c1, c2) -> {
                    if ("ABC-123".equalsIgnoreCase(c1.getPatente())) return -1;
                    if ("ABC-123".equalsIgnoreCase(c2.getPatente())) return 1;
                    return 0;
                })
                .toList();

        if (camionesDisponibles.isEmpty()) {
            log.warn("[Flujo 5] Planificación detenida: no hay camiones disponibles en depósito para {} donación(es) listas.",
                    donacionesListas.size());
            return;
        }

        double pesoTotalListo = donacionesListas.stream()
                .mapToDouble(d -> d.getPesoKg() != null ? d.getPesoKg() : 0.0)
                .sum();
        double volumenTotalListo = donacionesListas.stream()
                .mapToDouble(d -> d.getVolumen() != null ? d.getVolumen() : 0.0)
                .sum();

        Camion primerCamion = camionesDisponibles.getFirst();
        List<Camion> camionesParaPlanificar = (primerCamion.getCapacidadEnKg() >= pesoTotalListo
                && primerCamion.getVolumen() >= volumenTotalListo)
                ? List.of(primerCamion)
                : camionesDisponibles;

        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();

        List<PlanificadorRutaRequest> requestsApiRutas = planificadorDominio.generarLotes(camionesParaPlanificar,
                entidadesBeneficiarias);

        log.info("[Flujo 5] Iniciando planificación logística de rutas: donacionesListas={}, pesoTotal={} kg, volumenTotal={} m³, camionesSeleccionados={}/{}, lotesGenerados={}.",
                donacionesListas.size(), pesoTotalListo, volumenTotalListo, camionesParaPlanificar.size(), camionesDisponibles.size(), requestsApiRutas.size());

        requestsApiRutas.forEach(planificadorRutaRequest -> {
            log.info("[Flujo 5] Solicitando optimización de rutas: requestId={}, deliveries={}, camiones={}.",
                    planificadorRutaRequest.getRequestId(),
                    planificadorRutaRequest.getDeliveriesYDonaciones().size(),
                    planificadorRutaRequest.getTrucks().size());
            planificadorDominio.solicitarPlanificacion(
                    planificadorRutaRequest,
                    horarioComienzo,
                    horarioFin,
                    warehouseLatitude,
                    warehouseLongitude,
                    warehouseAddress);

            // Las donaciones pasan a estado EN_PLANIFICACION para evitar concurrencia sin locks
            planificadorRutaRequest.getDeliveriesYDonaciones().forEach(d -> d.getDonaciones().forEach(donacion -> {
                donacion.cambiarEstado(TipoDeEstadoDonacion.EN_PLANIFICACION);
                donacionRepository.guardar(donacion);
            }));

            planificadorRutasRepository.guardar(planificadorRutaRequest);
        });

        log.info("[Flujo 5] Solicitudes de optimización de rutas enviadas y persistidas: {} lote(s) en curso.", requestsApiRutas.size());
    }
}
