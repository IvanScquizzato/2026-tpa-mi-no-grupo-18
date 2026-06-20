package ar.edu.utn.frba.dds.logisticaService.rutasApi;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.*;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Ciudad;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.*;
import ar.edu.utn.frba.dds.logisticaService.main.services.impl.PlanificadorDeRutasServiceImpl;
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
        // Instanciamos el servicio inyectando los mocks y los valores de configuración simulados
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

        // Usamos los records reales en lugar de mocks
        Delivery delivery = new Delivery("1", -34.0, -58.0, "Calle Test 123", 10.0, 2.0);
        PlanificadorRutaRequest request = new PlanificadorRutaRequest(requestId, List.of(delivery), Collections.emptyList());
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(request));

        StopPlan stopPlan = new StopPlan(1, "1", LocalDateTime.now().plusHours(1));
        RoutePlan routePlan = new RoutePlan(
                "10", "route-1", LocalDateTime.now(), LocalDateTime.now().plusHours(2),
                15.0, 60, List.of(stopPlan)
        );
        RoutingData routingData = new RoutingData(List.of(routePlan), Collections.emptyList());
        RoutingResult result = new RoutingResult(null, "type", requestId, LocalDateTime.now(), routingData);

        // Mocks de repositorios para Donacion y Camion
        Donacion mockDonacion = new Donacion();
        when(donacionRepository.findById(1L)).thenReturn(Optional.of(mockDonacion));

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

    // =========================================================================
    // TESTS DE tratarPedidosNoRecibidos
    // =========================================================================

    @Test
    void tratarPedidosNoRecibidos_CuandoEstadoEsFailed_ActualizaDonacionesYBorraPlanificador() {
        // Arrange
        String requestId = "req-failed";
        Delivery delivery = new Delivery("99", -34.0, -58.0, "Dir", 1.0, 1.0);
        PlanificadorRutaRequest req = new PlanificadorRutaRequest(requestId, List.of(delivery), Collections.emptyList());

        when(planificadorRutasRepository.findAll()).thenReturn(List.of(req));

        RoutingError error = new RoutingError("ERROR_CODE", "Error message");
        PollingRoutingResult pollingResult = new PollingRoutingResult(
                requestId, "FAILED", null, null, null, error
        );

        // Simula la llamada GET de polling a la API externa
        when(restTemplate.exchange(
                eq("http://api.rutas.test/v1/plan-route/" + requestId),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(PollingRoutingResult.class)
        )).thenReturn(ResponseEntity.ok(pollingResult));

        Donacion donacion = new Donacion();
        donacion.setPedirRuta(false);
        when(donacionRepository.findById(99L)).thenReturn(Optional.of(donacion));

        // Act
        service.tratarPedidosNoRecibidos();

        // Assert
        assertTrue(donacion.getPedirRuta(), "Se debe volver a marcar la donación (pedirRuta = true) al fallar la planificación");
        verify(donacionRepository, times(1)).guardar(donacion);
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }

    // =========================================================================
    // TESTS DE generarRutas
    // =========================================================================

    @Test
    void generarRutas_EnviaPeticionYGestionaLasEntidades() {
        // Arrange
        Camion camion = new Camion();
        camion.setId(1L);
        camion.setCapacidadEnKg(1000.0);
        camion.setVolumen(50.0);
        when(camionRepository.findAll()).thenReturn(List.of(camion));

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        Direccion dir = new Direccion();
        dir.setLatitud(-34.0);
        dir.setLongitud(-58.0);
        dir.setCalle("Calle Beneficiaria");
        Ciudad ciudad = new Ciudad("CABA", null);
        dir.setCiudad(ciudad);
        entidad.setDireccion(dir);

        Donacion donacion = new Donacion();
        donacion.setId(100L);
        donacion.setPedirRuta(true);
        donacion.setRequierePesaje(false); // Solo pasa si NO requiere pesaje
        donacion.setPesoKg(10.0);
        donacion.setVolumen(2.0);
        entidad.agregarDonacionAsignada(donacion);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));

        // Simula la llamada POST que retorna un Void
        when(restTemplate.exchange(
                eq("http://api.rutas.test/v1/plan-route"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(Void.class)
        )).thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        // Verifica la invocación a la API externa
        verify(restTemplate, times(1)).exchange(anyString(),eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));

        // Verifica que se modificaron las donaciones (el lambda interno)
        verify(donacionRepository, times(1)).modificarTodos(any());

        // Verifica el guardado en el repositorio de planificadorRutas
        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository, times(1)).guardar(captor.capture());

        PlanificadorRutaRequest guardado = captor.getValue();
        assertNotNull(guardado.getRequestId());
        assertEquals(1, guardado.getDeliveries().size(), "Debería mapearse 1 delivery correspondiente a la donación asignada");
        assertEquals(1, guardado.getTrucks().size(), "Debería mapearse 1 camión disponible");
    }
    @Test
    void procesarRutas_ConEntregasNoAsignadas_VuelveAPedirRuta() {
        // Arrange
        String requestId = "req-unassigned";
        Delivery delivery = new Delivery("3", -34.0, -58.0, "Dir", 1.0, 1.0);
        PlanificadorRutaRequest request = new PlanificadorRutaRequest(requestId, List.of(delivery), Collections.emptyList());
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(request));

        // Simulamos el JSON donde "ENT-003" no pudo ser asignado
        UnassignedDelivery unassigned = new UnassignedDelivery("3", "Capacity exceeded");
        RoutingData routingData = new RoutingData(Collections.emptyList(), List.of(unassigned));
        RoutingResult result = new RoutingResult(null, "type", requestId, LocalDateTime.now(), routingData);

        Donacion donacionRechazada = new Donacion();
        donacionRechazada.setPedirRuta(false); // Inicialmente en false
        when(donacionRepository.findById(3L)).thenReturn(Optional.of(donacionRechazada));

        // Act
        service.procesarRutas(result);

        // Assert
        assertTrue(donacionRechazada.getPedirRuta(), "La donación no asignada debe volver a pedir ruta (pedirRuta = true)");
        verify(donacionRepository, times(1)).guardar(donacionRechazada);
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }

    @Test
    void tratarPedidosNoRecibidos_CuandoEstadoEsCompleted_ProcesaLasRutas() {
        // Arrange
        String requestId = "req-completed";
        Delivery delivery = new Delivery("1", -34.0, -58.0, "Dir", 1.0, 1.0);
        PlanificadorRutaRequest req = new PlanificadorRutaRequest(requestId, List.of(delivery), Collections.emptyList());
        when(planificadorRutasRepository.findAll()).thenReturn(List.of(req));
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(req)); // Lo va a buscar procesarRutas

        // Simulamos un PollingRoutingResult exitoso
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
        // Si procesó correctamente, debería haber eliminado el request de la base al finalizar
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }
    @Test
    void generarRutas_SoloIncluyeDonacionesValidas() {
        // Arrange
        when(camionRepository.findAll()).thenReturn(Collections.emptyList());

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setDireccion(new Direccion("Calle", 123, new Ciudad("CABA", null), -34.0, -58.0));

        // Donación 1: Válida
        Donacion d1 = new Donacion();
        d1.setId(1L); d1.setPedirRuta(true); d1.setRequierePesaje(false);

        // Donación 2: Requiere pesaje (Debería ser ignorada)
        Donacion d2 = new Donacion();
        d2.setId(2L); d2.setPedirRuta(true); d2.setRequierePesaje(true);

        // Donación 3: No pide ruta (Debería ser ignorada)
        Donacion d3 = new Donacion();
        d3.setId(3L); d3.setPedirRuta(false); d3.setRequierePesaje(false);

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

        List<Delivery> entregasEnviadas = captor.getValue().getDeliveries();
        assertEquals(1, entregasEnviadas.size(), "Solo 1 donación debió pasar los filtros");
        assertEquals("1", entregasEnviadas.get(0).deliveryCode(), "La donación que pasó el filtro debe ser la 1");
    }
    @Test
    void generarRutas_FormateaLaDireccionCorrectamente() {
        // Arrange
        when(camionRepository.findAll()).thenReturn(Collections.emptyList());

        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        Ciudad ciudad = new Ciudad("Ciudad Autónoma de Buenos Aires", null);
        entidad.setDireccion(new Direccion("Av. Medrano", 951, ciudad, -34.0, -58.0));

        Donacion d1 = new Donacion();
        d1.setId(10L); d1.setPedirRuta(true); d1.setRequierePesaje(false);
        entidad.agregarDonacionAsignada(d1);

        when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        ArgumentCaptor<PlanificadorRutaRequest> captor = ArgumentCaptor.forClass(PlanificadorRutaRequest.class);
        verify(planificadorRutasRepository).guardar(captor.capture());

        Delivery delivery = captor.getValue().getDeliveries().get(0);

        assertEquals("Av. Medrano 951, Ciudad Autónoma de Buenos Aires", delivery.address());
    }

    @Test
    void comunicarseConApi_ReintentaAnteError500() {
        // Arrange
        when(camionRepository.findAll()).thenReturn(Collections.emptyList());
        when(entidadBeneficiariaRepository.findAll()).thenReturn(Collections.emptyList());

        // Simulamos que la API devuelve error de servidor las dos primeras veces, y a la tercera funciona
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE))
                .thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        // El exchange debió llamarse exactamente 3 veces gracias al bucle de reintentos
        verify(restTemplate, times(3)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));
    }
    @Test
    void procesarRutas_EscenarioMasivo_MultiplesCamionesZonasDistantesYDistanciasCoherentes() {
        // =========================================================================
        // 1. ARRANGE: Preparación del estado del sistema y del Request original
        // =========================================================================
        String requestId = "req-mega-test-999";

        // Ubicaciones simuladas
        // Warehouse: Lat -34.3556, Lng -58.42015 (Zona Norte / San Fernando)
        // Destino 1 (CABA - Medrano): Lat -34.5985, Lng -58.4201 -> Aprox 27 km ida
        // Destino 2 (Banfield): Lat -34.7444, Lng -58.3961 -> Aprox 43 km ida
        // Destino 3 (Pilar): Lat -34.4588, Lng -58.9143 -> Lejos, requerirá otro camión

        Delivery delCaba = new Delivery("101", -34.5985, -58.4201, "Av. Medrano 951, CABA", 50.0, 0.5);
        Delivery delBanfield = new Delivery("102", -34.7444, -58.3961, "Maipú 250, Banfield", 100.0, 1.0);
        Delivery delPilar = new Delivery("103", -34.4588, -58.9143, "Ruta 8 Km 50, Pilar", 200.0, 2.0);
        Delivery delRechazado = new Delivery("104", -34.7444, -58.3961, "Maipú 250, Banfield", 5000.0, 50.0); // Muy pesado

        PlanificadorRutaRequest requestOriginal = new PlanificadorRutaRequest(
                requestId,
                List.of(delCaba, delBanfield, delPilar, delRechazado),
                Collections.emptyList()
        );
        when(planificadorRutasRepository.findById(requestId)).thenReturn(Optional.of(requestOriginal));

        // Mocks de Donaciones en BD
        Donacion dCaba = new Donacion(); dCaba.setId(101L);
        Donacion dBanfield = new Donacion(); dBanfield.setId(102L);
        Donacion dPilar = new Donacion(); dPilar.setId(103L);
        Donacion dRechazada = new Donacion(); dRechazada.setId(104L); dRechazada.setPedirRuta(false);

        when(donacionRepository.findById(101L)).thenReturn(Optional.of(dCaba));
        when(donacionRepository.findById(102L)).thenReturn(Optional.of(dBanfield));
        when(donacionRepository.findById(103L)).thenReturn(Optional.of(dPilar));
        when(donacionRepository.findById(104L)).thenReturn(Optional.of(dRechazada));

        // Mocks de Camiones en BD
        Camion camionCabaSur = new Camion(); camionCabaSur.setId(1L); camionCabaSur.setPatente("SUR-123");
        Camion camionNorte = new Camion(); camionNorte.setId(2L); camionNorte.setPatente("NOR-456");
        when(camionRepository.findById(1L)).thenReturn(Optional.of(camionCabaSur));
        when(camionRepository.findById(2L)).thenReturn(Optional.of(camionNorte));

        // =========================================================================
        // 2. ARRANGE: Simulación de la respuesta de la API externa
        // =========================================================================

        // Ruta 1 (Camión 1): Warehouse -> CABA -> Banfield -> Warehouse
        // Distancia coherente: 27km (Wh a Caba) + 16km (Caba a Banfield) + 43km (Banfield a Wh) = ~86 km
        StopPlan stopCaba = new StopPlan(1, "101", LocalDateTime.parse("2026-06-20T10:00:00"));
        StopPlan stopBanfield = new StopPlan(2, "102", LocalDateTime.parse("2026-06-20T11:30:00"));
        RoutePlan routeSur = new RoutePlan("1", "ROUTE-SUR", LocalDateTime.parse("2026-06-20T09:00:00"),
                LocalDateTime.parse("2026-06-20T13:00:00"), 86.5, 240, List.of(stopCaba, stopBanfield));

        // Ruta 2 (Camión 2): Warehouse -> Pilar -> Warehouse
        // Distancia coherente: ~46km ida + ~46km vuelta = ~92 km
        StopPlan stopPilar = new StopPlan(1, "103", LocalDateTime.parse("2026-06-20T09:45:00"));
        RoutePlan routeNorte = new RoutePlan("2", "ROUTE-NOR", LocalDateTime.parse("2026-06-20T09:00:00"),
                LocalDateTime.parse("2026-06-20T10:30:00"), 92.0, 90, List.of(stopPilar));

        // Entregas rechazadas
        UnassignedDelivery unassigned = new UnassignedDelivery("104", "Excede capacidad máxima de la flota");

        RoutingData routingData = new RoutingData(List.of(routeSur, routeNorte), List.of(unassigned));
        RoutingResult resultApi = new RoutingResult(null, "routing.completed", requestId, LocalDateTime.now(), routingData);

        // =========================================================================
        // 3. ACT: Ejecutamos el método
        // =========================================================================
        service.procesarRutas(resultApi);

        // =========================================================================
        // 4. ASSERT: Auditoría extrema del estado resultante
        // =========================================================================

        // A. Verificar Entregas creadas (deben ser 3, correspondientes a Caba, Banfield y Pilar)
        ArgumentCaptor<Entrega> entregaCaptor = ArgumentCaptor.forClass(Entrega.class);
        verify(entregaRepository, times(3)).guardar(entregaCaptor.capture());
        List<Entrega> entregasGuardadas = entregaCaptor.getAllValues();

        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Medrano")));
        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Maipú")));
        assertTrue(entregasGuardadas.stream().anyMatch(e -> e.getDireccionEntidad().contains("Ruta 8")));

        // B. Verificar Rutas creadas (Deben ser 2) y sus distancias
        ArgumentCaptor<Ruta> rutaCaptor = ArgumentCaptor.forClass(Ruta.class);
        verify(rutaRepository, times(2)).guardar(rutaCaptor.capture());
        List<Ruta> rutasGuardadas = rutaCaptor.getAllValues();

        Ruta rutaSurGuardada = rutasGuardadas.stream().filter(r -> r.getDistanciaARecorrer() == 86.5).findFirst().orElseThrow();
        Ruta rutaNorteGuardada = rutasGuardadas.stream().filter(r -> r.getDistanciaARecorrer() == 92.0).findFirst().orElseThrow();

        // Validar que la Ruta Sur tiene las paradas en el orden cronológico correcto
        assertEquals(2, rutaSurGuardada.getParadas().size());
        assertEquals(1, rutaSurGuardada.getParadas().get(0).getNumeroDeParada());
        assertEquals(LocalDateTime.parse("2026-06-20T10:00:00"), rutaSurGuardada.getParadas().get(0).getFechaEntrega());

        // C. Verificar asignación a Camiones
        ArgumentCaptor<Camion> camionCaptor = ArgumentCaptor.forClass(Camion.class);
        verify(camionRepository, times(2)).guardar(camionCaptor.capture());
        List<Camion> camionesGuardados = camionCaptor.getAllValues();

        Camion camion1Post = camionesGuardados.stream().filter(c -> c.getId() == 1L).findFirst().orElseThrow();
        Camion camion2Post = camionesGuardados.stream().filter(c -> c.getId() == 2L).findFirst().orElseThrow();

        assertEquals(1, camion1Post.getRutas().size(), "El camión 1 debe tener 1 ruta asignada");
        assertEquals(86.5, camion1Post.getRutas().get(0).getDistanciaARecorrer(), "El camión 1 debe tener la ruta Sur");
        assertEquals(1, camion2Post.getRutas().size(), "El camión 2 debe tener 1 ruta asignada");

        // D. Verificar la donación rechazada
        verify(donacionRepository, times(1)).guardar(dRechazada);
        assertTrue(dRechazada.getPedirRuta(), "La donación 104 rechazada por peso debe volver a pedirRuta = true");

        // E. Verificar limpieza
        verify(planificadorRutasRepository, times(1)).eliminar(requestId);
    }
}