package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.*;
import ar.edu.utn.frba.dds.logistica.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.DeliveryYDonaciones;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Ciudad;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logistica.main.repositories.*;
import ar.edu.utn.frba.dds.logistica.main.services.impl.PlanificadorDeRutasServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanificadorDeRutasServiceImplTest {

    @Mock private CamionRepository camionRepository;
    @Mock private PlanificadorRutasRepository planificadorRutasRepository;
    @Mock private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    @Mock private DonacionRepository donacionRepository;
    @Mock private EntregaRepository entregaRepository;
    @Mock private RutaRepository rutaRepository;
    @Mock private RestTemplate restTemplate;

    private PlanificadorDeRutasServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PlanificadorDeRutasServiceImpl(
                camionRepository, planificadorRutasRepository, entidadBeneficiariaRepository,
                donacionRepository, entregaRepository, rutaRepository, restTemplate,
                "http://api.rutas.test", "apikey123", "secret123",
                "Av. Deposito 123", -34.6, -58.4, 8, 18
        );
    }

    // =========================================================================
    // TESTS DE procesarRutas
    // =========================================================================

    @Test
    void procesarRutas_SiNoExisteRequest_NoHaceNada() {
        // Arrange
        RoutingResult result = new RoutingResult(null, "type", "req-123", LocalDateTime.now(), null);
        when(planificadorRutasRepository.findById("req-123")).thenReturn(Optional.empty());

        // Act
        service.procesarRutas(result);

        // Assert
        verify(rutaRepository, never()).guardar(any());
        verify(planificadorRutasRepository, never()).eliminar(anyString());
    }

    @Test
    void procesarRutas_ProcesaCorrectamenteLasRutasAsignadas() {
        // Arrange
        String requestId = "req-123";
        String expectedDeliveryCode = "199"; // Entidad 1 + Donación 99

        Delivery delivery = new Delivery(expectedDeliveryCode, -34.0, -58.0, "Calle Test 123", 10.0, 2.0);
        Donacion mockDonacion = new Donacion();
        mockDonacion.setId(99L); mockDonacion.setPesoKg(10.0); mockDonacion.setVolumen(2.0);

        DeliveryYDonaciones dvd = new DeliveryYDonaciones(delivery, List.of(mockDonacion));
        PlanificadorRutaRequest request = new PlanificadorRutaRequest(requestId, List.of(dvd), Collections.emptyList());
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(request));

        StopPlan stopPlan = new StopPlan(1, expectedDeliveryCode, LocalDateTime.now().plusHours(1));
        RoutePlan routePlan = new RoutePlan(
                "10", "route-1", LocalDateTime.now(), LocalDateTime.now().plusHours(2),
                15.0, 60, List.of(stopPlan)
        );
        RoutingData routingData = new RoutingData(List.of(routePlan), Collections.emptyList());
        RoutingResult result = new RoutingResult(null, "type", requestId, LocalDateTime.now(), routingData);

        Camion mockCamion = new Camion();
        mockCamion.setId(10L);
        when(camionRepository.findById(10L)).thenReturn(Optional.of(mockCamion));

        // Act
        service.procesarRutas(result);

        // Assert
        verify(entregaRepository, times(1)).guardar(any(Entrega.class));
        verify(rutaRepository, times(1)).guardar(any(Ruta.class));
        verify(camionRepository, times(1)).guardar(mockCamion);
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
        assertFalse(mockCamion.getRutas().isEmpty(), "Al camión se le debió asignar la nueva ruta generada");
    }

    @Test
    void procesarRutas_ConEntregasNoAsignadas_VuelveAPedirRuta() {
        // Arrange
        String requestId = "req-unassigned";
        String deliveryCode = "355";

        Delivery delivery = new Delivery(deliveryCode, -34.0, -58.0, "Dir", 4.0, 1.0);
        Donacion donacionRechazada = new Donacion();
        donacionRechazada.setId(55L); donacionRechazada.setEstado(TipoDeEstadoDonacion.EN_PLANIFICACION);
        donacionRechazada.setPesoKg(4.0); donacionRechazada.setVolumen(1.0);

        DeliveryYDonaciones dvd = new DeliveryYDonaciones(delivery, List.of(donacionRechazada));
        PlanificadorRutaRequest request = new PlanificadorRutaRequest(requestId, List.of(dvd), Collections.emptyList());
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(request));

        UnassignedDelivery unassigned = new UnassignedDelivery(deliveryCode, "Capacity exceeded");
        RoutingData routingData = new RoutingData(Collections.emptyList(), List.of(unassigned));
        RoutingResult result = new RoutingResult(null, "type", requestId, LocalDateTime.now(), routingData);

        // Act
        service.procesarRutas(result);

        // Assert
        assertEquals(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR, donacionRechazada.getEstado(), "La donación no asignada debe volver a lista para planificar");
        verify(donacionRepository, times(1)).guardar(donacionRechazada);
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }

    // =========================================================================
    // TESTS DE tratarPedidosNoRecibidos
    // =========================================================================

    @Test
    void tratarPedidosNoRecibidos_CuandoEstadoEsFailed_ActualizaDonacionesYBorraPlanificador() {
        // Arrange
        String requestId = "req-failed";
        Delivery delivery = new Delivery("991", -34.0, -58.0, "Dir", 4.0, 1.0);
        Donacion donacion = new Donacion();
        donacion.setId(1L); donacion.setEstado(TipoDeEstadoDonacion.EN_PLANIFICACION);
        donacion.setPesoKg(4.0); donacion.setVolumen(1.0);

        DeliveryYDonaciones dvd = new DeliveryYDonaciones(delivery, List.of(donacion));
        PlanificadorRutaRequest req = new PlanificadorRutaRequest(requestId, List.of(dvd), Collections.emptyList());

        when(planificadorRutasRepository.findAll()).thenReturn(List.of(req));

        RoutingError error = new RoutingError("ERROR_CODE", "Error message");
        PollingRoutingResult pollingResult = new PollingRoutingResult(
                requestId, "FAILED", null, null, null, error
        );

        when(restTemplate.exchange(
                eq("http://api.rutas.test/v1/plan-route/" + requestId),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(PollingRoutingResult.class)
        )).thenReturn(ResponseEntity.ok(pollingResult));

        // Act
        service.tratarPedidosNoRecibidos();

        // Assert
        assertEquals(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR, donacion.getEstado(), "Se debe volver a marcar la donación al fallar la planificación");
        verify(donacionRepository, times(1)).guardar(donacion);
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }

    @Test
    void tratarPedidosNoRecibidos_CuandoEstadoEsCompleted_ProcesaLasRutas() {
        // Arrange
        String requestId = "req-completed";
        Delivery delivery = new Delivery("12", -34.0, -58.0, "Dir", 1.0, 1.0);
        Donacion d = new Donacion(); d.setId(2L); d.setPesoKg(1.0); d.setVolumen(1.0);
        DeliveryYDonaciones dvd = new DeliveryYDonaciones(delivery, List.of(d));
        PlanificadorRutaRequest req = new PlanificadorRutaRequest(requestId, List.of(dvd), Collections.emptyList());

        when(planificadorRutasRepository.findAll()).thenReturn(List.of(req));
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(req));

        RoutingData mockData = new RoutingData(Collections.emptyList(), Collections.emptyList());
        PollingRoutingResult pollingResult = new PollingRoutingResult(
                requestId, "COMPLETED", null, null, mockData, null
        );

        when(restTemplate.exchange(
                eq("http://api.rutas.test/v1/plan-route/" + requestId),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(PollingRoutingResult.class)
        )).thenReturn(ResponseEntity.ok(pollingResult));

        // Act
        service.tratarPedidosNoRecibidos();

        // Assert
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }

    // =========================================================================
    // TESTS DE generarRutas
    // =========================================================================

    @Test
    void generarRutas_EnviaPeticionYGestionaLasEntidades() {
        // Arrange
        Camion camion = new Camion();
        camion.setId(1L); camion.setCapacidadEnKg(1000.0); camion.setVolumen(50.0);
        when(camionRepository.findAll()).thenReturn(List.of(camion));

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setId(1L);
        Direccion dir = new Direccion("Calle Beneficiaria", 123, new Ciudad("CABA", null), -34.0, -58.0);
        entidad.setDireccion(dir);

        Donacion donacion = new Donacion();
        donacion.setId(100L); donacion.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
        donacion.setPesoKg(10.0); donacion.setVolumen(2.0);
        entidad.agregarDonacionAsignada(donacion);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        verify(donacionRepository, times(1)).guardar(donacion);
        assertEquals(TipoDeEstadoDonacion.EN_PLANIFICACION, donacion.getEstado());

        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository, times(1)).guardar(captor.capture());

        PlanificadorRutaRequest guardado = captor.getValue();
        assertNotNull(guardado.getRequestId());
        assertEquals(1, guardado.getDeliveriesYDonaciones().size());
        assertEquals(1, guardado.getTrucks().size());
    }

    @Test
    void generarRutas_SoloIncluyeDonacionesValidas() {
        // Arrange
        Camion camion = new Camion();
        camion.setId(1L); camion.setCapacidadEnKg(1000.0); camion.setVolumen(50.0);
        when(camionRepository.findAll()).thenReturn(List.of(camion));

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setId(2L);
        entidad.setDireccion(new Direccion("Calle", 123, new Ciudad("CABA", null), -34.0, -58.0));

        Donacion d1 = new Donacion(); d1.setId(10L); d1.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR); d1.setPesoKg(4.0); d1.setVolumen(1.0);
        Donacion d2 = new Donacion(); d2.setId(20L); d2.setEstado(TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE); d2.setPesoKg(4.0); d2.setVolumen(1.0);
        Donacion d3 = new Donacion(); d3.setId(30L); d3.setEstado(TipoDeEstadoDonacion.ASIGNADA_A_RUTA); d3.setPesoKg(4.0); d3.setVolumen(1.0);

        entidad.agregarDonacionAsignada(d1);
        entidad.agregarDonacionAsignada(d2);
        entidad.agregarDonacionAsignada(d3);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository, times(1)).guardar(captor.capture());

        List<DeliveryYDonaciones> listado = captor.getValue().getDeliveriesYDonaciones();
        assertEquals(1, listado.size());
        // Código esperado: EntidadId (2) + PrimeraDonacionId (10) = "210"
        assertEquals("210", listado.get(0).getDelivery().deliveryCode());
        assertEquals(1, listado.get(0).getDonaciones().size());
    }

    @Test
    void comunicarseConApi_ReintentaAnteError500() {
        // Arrange
        Camion camion = new Camion();
        camion.setId(1L); camion.setCapacidadEnKg(1000.0); camion.setVolumen(50.0);
        when(camionRepository.findAll()).thenReturn(List.of(camion));

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setId(1L);
        entidad.setDireccion(new Direccion("Calle Beneficiaria", 123, new Ciudad("CABA", null), -34.0, -58.0));
        Donacion donacion = new Donacion();
        donacion.setId(100L); donacion.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
        donacion.setPesoKg(10.0); donacion.setVolumen(2.0);
        entidad.agregarDonacionAsignada(donacion);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));

        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        verify(restTemplate, times(3)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));
    }

    // =========================================================================
    // NUEVO TEST: DIVISIÓN POR LOTES DE ENTEGAS (MAXIMO POR LOTE = 2 DELIVERIES)
    // =========================================================================
    @Test
    void generarRutas_SeparaEnMultiplesRequestsCuandoLosDeliveriesExcedenElMaximoPorLote() {
        // Arrange
        service.setMaximoPorLote(2); // Forzamos corte cada 2 deliveries enviados a la API

        // Creamos un camión con mucha capacidad para que el corte sea puramente por maximoPorLote
        Camion camionGrande = new Camion();
        camionGrande.setId(1L); camionGrande.setCapacidadEnKg(9000.0); camionGrande.setVolumen(9000.0);
        when(camionRepository.findAll()).thenReturn(List.of(camionGrande));

        // Creamos 3 entidades separadas (cada una generará 1 delivery independiente de 1 donación)
        List<EntidadBeneficiaria> entidades = new ArrayList<>();
        for (long i = 1; i <= 3; i++) {
            EntidadBeneficiaria e = new EntidadBeneficiaria();
            e.setId(i);
            e.setDireccion(new Direccion("Calle " + i, (int)i, new Ciudad("CABA", null), -34.0, -58.0));

            Donacion d = new Donacion();
            d.setId(i * 10); d.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
            d.setPesoKg(10.0); d.setVolumen(1.0);
            e.agregarDonacionAsignada(d);
            entidades.add(e);
        }

        when(entidadBeneficiariaRepository.findAll()).thenReturn(entidades);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        // Tenemos 3 deliveries en total. Con maximoPorLote = 2, se deben generar 2 Requests API (uno de 2 y otro de 1)
        verify(restTemplate, times(2)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));

        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository, times(2)).guardar(captor.capture());

        List<PlanificadorRutaRequest> requestsGuardados = captor.getAllValues();
        assertEquals(2, requestsGuardados.size());
        assertEquals(2, requestsGuardados.get(0).getDeliveriesYDonaciones().size(), "El primer lote debe contener 2 deliveries");
        assertEquals(1, requestsGuardados.get(1).getDeliveriesYDonaciones().size(), "El segundo lote debe contener el delivery restante");
    }

    @Test
    void procesarRutas_EscenarioMasivo_MultiplesCamionesZonasDistantesYDistanciasCoherentes() {
        // Arrange
        String requestId = "req-mega-test-999";

        Delivery delCaba = new Delivery("1011", -34.5985, -58.4201, "Av. Medrano 951, CABA", 50.0, 0.5);
        Delivery delBanfield = new Delivery("1022", -34.7444, -58.3961, "Maipú 250, Banfield", 100.0, 1.0);
        Delivery delPilar = new Delivery("1033", -34.4588, -58.9143, "Ruta 8 Km 50, Pilar", 200.0, 2.0);
        Delivery delRechazado = new Delivery("1044", -34.7444, -58.3961, "Maipú 250, Banfield", 5000.0, 50.0);

        Donacion dCaba = new Donacion(); dCaba.setId(1L); dCaba.setPesoKg(50.0); dCaba.setVolumen(0.5);
        Donacion dBanfield = new Donacion(); dBanfield.setId(2L); dBanfield.setPesoKg(100.0); dBanfield.setVolumen(1.0);
        Donacion dPilar = new Donacion(); dPilar.setId(3L); dPilar.setPesoKg(200.0); dPilar.setVolumen(2.0);
        Donacion dRechazada = new Donacion(); dRechazada.setId(4L); dRechazada.setEstado(TipoDeEstadoDonacion.EN_PLANIFICACION); dRechazada.setPesoKg(5000.0); dRechazada.setVolumen(50.0);

        List<DeliveryYDonaciones> dvds = List.of(
                new DeliveryYDonaciones(delCaba, List.of(dCaba)),
                new DeliveryYDonaciones(delBanfield, List.of(dBanfield)),
                new DeliveryYDonaciones(delPilar, List.of(dPilar)),
                new DeliveryYDonaciones(delRechazado, List.of(dRechazada))
        );

        PlanificadorRutaRequest requestOriginal = new PlanificadorRutaRequest(requestId, dvds, Collections.emptyList());
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(requestOriginal));

        Camion camionCabaSur = new Camion(); camionCabaSur.setId(1L); camionCabaSur.setPatente("SUR-123");
        Camion camionNorte = new Camion(); camionNorte.setId(2L); camionNorte.setPatente("NOR-456");
        when(camionRepository.findById(1L)).thenReturn(Optional.of(camionCabaSur));
        when(camionRepository.findById(2L)).thenReturn(Optional.of(camionNorte));

        StopPlan stopCaba = new StopPlan(1, "1011", LocalDateTime.parse("2026-06-20T10:00:00"));
        StopPlan stopBanfield = new StopPlan(2, "1022", LocalDateTime.parse("2026-06-20T11:30:00"));
        RoutePlan routeSur = new RoutePlan("1", "ROUTE-SUR", LocalDateTime.parse("2026-06-20T09:00:00"),
                LocalDateTime.parse("2026-06-20T13:00:00"), 86.5, 240, List.of(stopCaba, stopBanfield));

        StopPlan stopPilar = new StopPlan(1, "1033", LocalDateTime.parse("2026-06-20T09:45:00"));
        RoutePlan routeNorte = new RoutePlan("2", "ROUTE-NOR", LocalDateTime.parse("2026-06-20T09:00:00"),
                LocalDateTime.parse("2026-06-20T10:30:00"), 92.0, 90, List.of(stopPilar));

        UnassignedDelivery unassigned = new UnassignedDelivery("1044", "Excede capacidad máxima de la flota");

        RoutingData routingData = new RoutingData(List.of(routeSur, routeNorte), List.of(unassigned));
        RoutingResult resultApi = new RoutingResult(null, "routing.completed", requestId, LocalDateTime.now(), routingData);

        // Act
        service.procesarRutas(resultApi);

        // Assert
        ArgumentCaptor<Entrega> entregaCaptor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaRepository, times(3)).guardar(entregaCaptor.capture());
        List<Entrega> entregasGuardadas = entregaCaptor.getAllValues();

        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Medrano")));
        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Maipú")));
        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Ruta 8")));

        ArgumentCaptor<Ruta> rutaCaptor = ArgumentCaptor.forClass(Ruta.class);
        verify(rutaRepository, times(2)).guardar(rutaCaptor.capture());
        List<Ruta> rutasGuardadas = rutaCaptor.getAllValues();

        Ruta rutaSurGuardada = rutasGuardadas.stream().filter(r -> r.getDistanciaARecorrer() == 86.5).findFirst().orElseThrow();
        assertEquals(2, rutaSurGuardada.getParadas().size());

        verify(donacionRepository, times(1)).guardar(dRechazada);
        assertEquals(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR, dRechazada.getEstado());
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }
    @Test
    void generarRutas_FraccionaDeliveriesCuandoLasDonacionesExcedenLaCapacidadMaxDeLosCamiones() {
        // Arrange
        // Configurar un único camión con capacidad máxima estricta de 50 kg
        Camion camionLimitado = new Camion();
        camionLimitado.setId(1L);
        camionLimitado.setCapacidadEnKg(50.0);
        camionLimitado.setVolumen(50.0);
        when(camionRepository.findAll()).thenReturn(List.of(camionLimitado));

        // Configurar la entidad beneficiaria de destino
        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setId(10L);
        entidad.setDireccion(new Direccion("Av. Corrientes", 1234, new Ciudad("CABA", null), -34.6, -58.4));

        // Donación 1: 40 kg (Entra perfectamente en el camión de 50 kg)
        Donacion d1 = new Donacion();
        d1.setId(101L); d1.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
        d1.setPesoKg(40.0); d1.setVolumen(5.0);

        // Donación 2: 20 kg (40 + 20 = 60 kg. Supera los 50 kg del camión, forzando el fraccionamiento)
        Donacion d2 = new Donacion();
        d2.setId(102L); d2.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
        d2.setPesoKg(20.0); d2.setVolumen(5.0);

        entidad.agregarDonacionAsignada(d1);
        entidad.agregarDonacionAsignada(d2);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository, times(1)).guardar(captor.capture());

        PlanificadorRutaRequest requestGuardado = captor.getValue();
        List<DeliveryYDonaciones> deliveriesGuardados = requestGuardado.getDeliveriesYDonaciones();

        // 1. Validar que se crearon 2 entregas separadas para la misma entidad debido al peso
        assertEquals(2, deliveriesGuardados.size(), "Debería haber fraccionado las donaciones en 2 entregas independientes por exceso de capacidad");

        // 2. Validar la integridad del primer Delivery (Debe contener solo la Donación 1)
        DeliveryYDonaciones primerEnvio = deliveriesGuardados.get(0);
        assertEquals("10101", primerEnvio.getDelivery().deliveryCode(), "El código del primer delivery debe ser entidadId + donacionId");
        assertEquals(40.0, primerEnvio.getDelivery().WeightKg(), "El peso del primer delivery debe ser exactamente el de la donación 1");
        assertEquals(1, primerEnvio.getDonaciones().size());
        assertEquals(101L, primerEnvio.getDonaciones().get(0).getId());

        // 3. Validar la integridad del segundo Delivery (Debe contener la Donación 2 que no cupo en el anterior)
        DeliveryYDonaciones segundoEnvio = deliveriesGuardados.get(1);
        assertEquals("10102", segundoEnvio.getDelivery().deliveryCode(), "El código del segundo delivery debe mapear el remanente");
        assertEquals(20.0, segundoEnvio.getDelivery().WeightKg(), "El peso del segundo delivery debe reflejar la donación fraccionada");
        assertEquals(1, segundoEnvio.getDonaciones().size());
        assertEquals(102L, segundoEnvio.getDonaciones().get(0).getId());
    }
}
