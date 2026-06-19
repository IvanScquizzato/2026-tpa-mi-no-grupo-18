package ar.edu.utn.frba.dds.logisticaService.rutasApi;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.*;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Ruta;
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
        when(restTemplate.postForEntity(
                eq("http://api.rutas.test/v1/plan-route"),
                any(HttpEntity.class),
                eq(Void.class)
        )).thenReturn(ResponseEntity.ok().build());

        // Act
        service.generarRutas();

        // Assert
        // Verifica la invocación a la API externa
        verify(restTemplate, times(1)).postForEntity(anyString(), any(HttpEntity.class), eq(Void.class));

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
}