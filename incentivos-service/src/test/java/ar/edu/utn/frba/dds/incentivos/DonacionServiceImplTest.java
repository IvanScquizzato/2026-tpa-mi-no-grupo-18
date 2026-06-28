package ar.edu.utn.frba.dds.incentivos;

import ar.edu.utn.frba.dds.incentivos.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.DonacionServiceImpl;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.DonanteServiceImpl;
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

    @Captor
    ArgumentCaptor<Donacion> donacionArgumentCaptor;

    private Donante donante;
    private CrearDonacionRequest req;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setId(1L);
        donante.setDonaciones(new ArrayList<>());
        donante.setMisionesCompletadas(new ArrayList<>());
        donante.setInsignias(new ArrayList<>());

        CategoriaDonante catColaborador = new CategoriaDonante("COLABORADOR", null, 1);
        Mision m1 = new MisionHabilDonador(new Insignia("Primer Paso"), 5.0);
        m1.setCategoria(catColaborador);
        catColaborador.setPrimeraMision(m1);

        donante.setCategoria(catColaborador);
        donante.setMisionActual(m1);
        donante.setProgresoMisionActual(m1.calcularProgreso(donante));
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
        assertEquals("COLABORADOR", donante.getCategoria().getNombre());

        // Arrange
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 2.0, "Ropa", "Indumentaria", null);

        // Act
        service.agregarDonacion(req);

        // Assert
        assertNotEquals("SOSTENEDOR", donante.getCategoria().getNombre());
    }

    @Test
    void actualizarDonacion_asignaEntidadBeneficiaria() throws Exception {
        // Arrange
        Donacion donacion = new Donacion();
        donacion.setId(10L);
        donacion.setIdDonante(1L);
        donacion.setNombreDeLaEntidadQueRecibe(null);

        Donante donante = new Donante();
        donante.setId(1L);
        donante.setDonaciones(new ArrayList<>());
        donante.setMisionesCompletadas(new ArrayList<>());
        donante.setInsignias(new ArrayList<>());

        CategoriaDonante catColaborador = new CategoriaDonante("COLABORADOR", null, 1);
        Mision m1 = new MisionHabilDonador(new Insignia("Primer Paso"), 5.0);
        m1.setCategoria(catColaborador);
        catColaborador.setPrimeraMision(m1);
        donante.setCategoria(catColaborador);
        donante.setMisionActual(m1);
        donante.setProgresoMisionActual(m1.calcularProgreso(donante));

        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));
        when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));
        ActualizarDonacionRequest req = new ActualizarDonacionRequest(10L, "Fundación X");

        // Act
        Donacion resultado = service.actualizarDonacion(req.idDonacion(), req.razonSocialEntidadBeficiaria());

        // Assert
        assertEquals("Fundación X", resultado.getNombreDeLaEntidadQueRecibe());
        verify(donacionRepository, times(1)).actualizar(donacion);
    }

    @Test
    void agregarDonacion_completaMision_subeDeCategoriaConPrints() {
        // Arrange
        System.out.println("\n=== INICIO TEST: agregarDonacion_completaMision_subeDeCategoriaConPrints ===");

        // Creamos la categoría inicial COLABORADOR y su misión m1
        CategoriaDonante catColaborador = new CategoriaDonante("COLABORADOR", null, 1);
        Mision m1 = new MisionHabilDonador(new Insignia("Primer Paso"), 5.0);
        m1.setCategoria(catColaborador);
        catColaborador.setPrimeraMision(m1);

        // Creamos la siguiente categoría SOSTENEDOR y su misión m2
        CategoriaDonante catSostenedor = new CategoriaDonante("SOSTENEDOR", null, 1);
        Mision m2 = new MisionHabilDonador(new Insignia("Segundo Paso"), 10.0);
        m2.setCategoria(catSostenedor);
        catSostenedor.setPrimeraMision(m2);

        // Encadenamos las misiones
        m1.setMisionSiguiente(m2);
        m2.setMisionAnterior(m1);

        // Configuramos al donante en su estado inicial
        donante.setCategoria(catColaborador);
        donante.setMisionActual(m1);
        donante.setProgresoMisionActual(m1.calcularProgreso(donante));

        System.out.println("Donante inicial:");
        System.out.println(" - Categoria: " + donante.getCategoria().getNombre());
        System.out.println(" - Mision actual: " + donante.getMisionActual().getInsignia().getDescripcion());
        System.out.println(" - Progreso inicial: " + donante.getProgresoMisionActual().getProgreso() + "%");

        // Mockeamos el servicio para que devuelva nuestro donante
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));

        // Creamos una donación de 5.0 para completar la primera misión
        req = new CrearDonacionRequest(null, 1L, LocalDate.now(), 5.0, "Ropa", "Indumentaria", null);

        // Act
        System.out.println("\nRegistrando donacion de 5.0 bienes...");
        service.agregarDonacion(req);

        // Assert/Prints
        System.out.println("\nEstado del donante tras la donacion:");
        System.out.println(" - Nueva Categoria: " + donante.getCategoria().getNombre());
        System.out.println(" - Mision actual asignada: " + (donante.getMisionActual() != null ? donante.getMisionActual().getInsignia().getDescripcion() : "Ninguna"));
        System.out.println(" - Categorias completadas: " + donante.getCategoriasCompletadas().stream().map(c -> c.getCategoria().getNombre()).toList());
        System.out.println(" - Insignias ganadas: " + donante.getInsignias().stream().map(Insignia::getDescripcion).toList());

        assertEquals("SOSTENEDOR", donante.getCategoria().getNombre());
        assertEquals(m2, donante.getMisionActual());
        assertEquals(1, donante.getCategoriasCompletadas().size());
        assertEquals("COLABORADOR", donante.getCategoriasCompletadas().get(0).getCategoria().getNombre());
        assertEquals(1, donante.getInsignias().size());
        assertEquals("Primer Paso", donante.getInsignias().get(0).getDescripcion());

        System.out.println("=== FIN TEST: agregarDonacion_completaMision_subeDeCategoriaConPrints ===\n");
    }
}

