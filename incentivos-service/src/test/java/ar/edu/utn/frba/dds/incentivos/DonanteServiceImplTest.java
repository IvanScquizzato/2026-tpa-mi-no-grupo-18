package ar.edu.utn.frba.dds.incentivos;

import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.DonanteResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteObserverFactory;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.MisionService;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.DonanteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonanteServiceImplTest {

    @Mock
    private DonanteRepository donanteRepository;

    @Mock
    private DonanteObserverFactory observerFactory;

    @Mock
    private MisionService misionService;

    @InjectMocks
    private DonanteServiceImpl donanteService;

    private Donante donanteGuardado;

    @BeforeEach
    void setUp() {
        donanteGuardado = new Donante();
        donanteGuardado.setId(100L);
        donanteGuardado.setNombreUsuario("testUser");
    }

    @Test
    @DisplayName("agregarDonante guarda el donante con el ID recibido de donaciones-service")
    void agregarDonanteGuardaIdDeOrigen() {
        CrearDonanteRequest req = new CrearDonanteRequest(100L, "testUser", List.of());

        when(donanteRepository.findById(100L)).thenReturn(Optional.empty());
        when(misionService.obtenerPrimeraMision()).thenReturn(Optional.empty());

        DonanteResponse response = donanteService.agregarDonante(req);

        ArgumentCaptor<Donante> captor = ArgumentCaptor.forClass(Donante.class);
        verify(donanteRepository, times(1)).save(captor.capture());

        Donante guardado = captor.getValue();
        assertEquals(100L, guardado.getId(), "El ID recibido de donaciones debe persistirse");
        assertEquals(100L, response.id());
    }

    @Test
    @DisplayName("agregarDonante es idempotente si ya existe por id")
    void agregarDonanteIdempotenteSiExiste() {
        CrearDonanteRequest req = new CrearDonanteRequest(100L, "testUser", List.of());

        when(donanteRepository.findById(100L)).thenReturn(Optional.of(donanteGuardado));

        DonanteResponse response = donanteService.agregarDonante(req);

        assertNotNull(response);
        assertEquals(100L, response.id());
        verify(donanteRepository, never()).save(any());
    }

    @Test
    @DisplayName("findById busca directamente por PK")
    void findByIdDirecto() {
        when(donanteRepository.findById(100L)).thenReturn(Optional.of(donanteGuardado));

        Optional<Donante> resultado = donanteService.findById(100L);

        assertTrue(resultado.isPresent());
        assertEquals(100L, resultado.get().getId());
    }
}
