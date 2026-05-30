package ar.edu.utn.frba.dds.incentivosService;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.FactoryCategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.TipoCategoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.impl.DonacionServiceImpl;
import ar.edu.utn.frba.dds.incentivosService.main.services.impl.DonanteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DonacionServiceImplTest {
    @Mock
    DonanteServiceImpl donanteService;
    @Mock
    DonacionRepository donacionRepository;
    @Mock
    MensajeDifusionRepository mensajeDifusionRepository;
    @InjectMocks
    DonacionServiceImpl service;

    // Averiguar que carajo es
    @Captor
    ArgumentCaptor<Donacion> donacionArgumentCaptor;
    // Averiguar que carajo es

    private Donante donante;
    private CrearDonacionRequest req;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setId(1L);
        donante.setDonaciones(new ArrayList<>());
        donante.setMisionesCompletadas(new ArrayList<>());
        donante.setInsignias(new ArrayList<>());

        FactoryCategoriaDonante.setProveedorColaborador(() ->
                new ArrayList<>(List.of(new MisionHabilDonador(new Insignia("Primer Paso"), 5.0)))
        );
        donante.setCategoria(FactoryCategoriaDonante.crearCategoriaDonante(donante, TipoCategoria.COLABORADOR));
    }

    @Test
    void agregarDonacion_noCompletaMision_guardarDonacionSinDifusion() {
        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 3.0, "Ropa", "Indumentaria", null);
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));

        // Act
        Donacion resultado = service.agregarDonacion(req);

        // Assert
        assertNotNull(resultado);
        assertEquals(3, resultado.getCantidadDeBien());
        assertEquals(0, donante.getMisionesCompletadas().size());
        verify(mensajeDifusionRepository, never()).guardarMensaje(any());
        verify(donacionRepository, times(1)).guardar(any());
        verify(donanteService, times(1)).guardarDonante(donante);
    }

    @Test
    void agregarDonacion_completaMision_guardaDonacionYCreaDifusion() {
        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 5.0, "Ropa", "Indumentaria", null);
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));

        // Act
        Donacion resultado = service.agregarDonacion(req);

        // Assert
        assertEquals(1, donante.getMisionesCompletadas().size());
        assertEquals(1, donante.getInsignias().size());
        assertEquals("Primer Paso", donante.getInsignias().get(0).getDescripcion());
        verify(mensajeDifusionRepository, times(1)).guardarMensaje(any());
    }

    @Test
    void agregarDonacion_mensajeDifusionTieneDatosCorrectos() {
        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 5.0, "Ropa", "Indumentaria", null);
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));

        // Act
        service.agregarDonacion(req);

        // Assert
        ArgumentCaptor<MensajeDifusion> captor = ArgumentCaptor.forClass(MensajeDifusion.class);
        verify(mensajeDifusionRepository).guardarMensaje(captor.capture());
        MensajeDifusion mensaje = captor.getValue();

        assertEquals("1", mensaje.getNombreUsuario());
        assertEquals("Primer Paso", mensaje.getNombreInsignia());
        assertEquals("MisionHabilDonador", mensaje.getTipoMision());
        assertEquals(MensajeDifusion.EstadoMensaje.NUEVO, mensaje.getEstado());
    }

    @Test
    void agregarDonacion_donanteNoExistente_lanzaExcepcion() {
        // Arrange
        req = new CrearDonacionRequest(null, 999L, LocalDate.now(), 5.0, "Ropa", "Indumentaria", null);
        when(donanteService.findById(999L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RuntimeException.class, () -> service.agregarDonacion(req));

        // Assert
        verifyNoInteractions(donacionRepository, mensajeDifusionRepository);
    }

    @Test
    void agregarDonacion_consecutivas_completaMisionYNoSubeDeCategoria() {
        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 3.0, "Ropa", "Indumentaria", null);
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));

        // Act
        service.agregarDonacion(req);

        // Assert
        assertEquals(TipoCategoria.COLABORADOR, donante.getCategoria().getCategoria());

        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 2.0, "Ropa", "Indumentaria", null);

        // Act
        service.agregarDonacion(req);

        // Assert
        assertNotEquals(TipoCategoria.SOSTENEDOR, donante.getCategoria().getCategoria());
    }

    @Test
    void actualizarDonacion_asignaEntidadBeneficiaria() throws Exception {
        // Arrange
        Donacion donacion = new Donacion();
        donacion.setId(10L);
        donacion.setEntidadBeneficiaria(null);

        when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));
        ActualizarDonacionRequest req = new ActualizarDonacionRequest(10L, "Fundación X");

        // Act
        Donacion resultado = service.actualizarDonacion(req);

        // Assert
        assertNotNull(resultado.getEntidadBeneficiaria());
        assertEquals("Fundación X", resultado.getEntidadBeneficiaria().getRazonSocial());
        verify(donacionRepository, times(1)).actualizar(donacion);
    }
}
