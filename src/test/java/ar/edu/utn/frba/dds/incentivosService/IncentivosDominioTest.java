package ar.edu.utn.frba.dds.incentivosService;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.FactoryCategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.TipoCategoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.MisionCompletitud;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.MisionRacha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IncentivosDominioTest {

    private Donante donante;
    private Insignia insigniaColaborador;
    private MisionHabilDonador misionColaborador;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setDonaciones(new ArrayList<>());
        donante.setMisionesCompletadas(new ArrayList<>());
        donante.setInsignias(new ArrayList<>());

        insigniaColaborador = new Insignia("Primer Paso - Test");

        // Inyectamos lambdas que retornan listas de misiones frescas
        FactoryCategoriaDonante.setProveedorColaborador(() -> {
            misionColaborador = new MisionHabilDonador(insigniaColaborador, 5.0);
            return new ArrayList<>(List.of(misionColaborador));
        });

        FactoryCategoriaDonante.setProveedorSostenedor(() ->
                new ArrayList<>(List.of(
                        new MisionRacha(new Insignia("Constancia Test"), 3.0),
                        new MisionCompletitud(new Insignia("Impacto Test"), 3.0)
                ))
        );

        FactoryCategoriaDonante.setProveedorTransformador(() ->
                new ArrayList<>(List.of(
                        new MisionHabilDonador(new Insignia("Mega Donador Test"), 500.0)
                ))
        );

        // Le asignamos la categoría inicial llamando a la factory ya configurada
        donante.setCategoria(FactoryCategoriaDonante.crearCategoriaDonante(donante, TipoCategoria.COLABORADOR));
    }

    @Test
    void testRegistrarDonacion_IncrementaProgresoSinCompletarMision() {
        // Arrange
        Donacion donacionParcial = new Donacion();
        donacionParcial.setCantidadDeBien(3); // 3 de 5 requeridos

        CategoriaDonante categoriaActual = donante.getCategoria();

        // Act
        categoriaActual.registrarDonacion(donacionParcial);

        // Assert
        assertTrue(categoriaActual.getProgresoMisionActual() > 0.0);
        assertTrue(categoriaActual.getProgresoMisionActual() < 100.0);

        // Verificamos que no se disparó ningún evento de completitud
        assertFalse(donante.getInsignias().contains(insigniaColaborador));
        assertFalse(donante.getMisionesCompletadas().contains(misionColaborador));
    }

    @Test
    void testRegistrarDonacion_CompletaMisionYSubreDeCategoria() {
        // Arrange
        Donacion donacionSuficiente = new Donacion();
        donacionSuficiente.setCantidadDeBien(5); // 5 de 5 -> Completa la misión única de Colaborador

        CategoriaDonante categoriaAntesDelRegistro = donante.getCategoria();

        // Act
        categoriaAntesDelRegistro.registrarDonacion(donacionSuficiente);

        // Assert: Efectos a nivel Donante
        assertTrue(donante.getMisionesCompletadas().contains(misionColaborador), "El donante debe tener la misión en su historial");
        assertTrue(donante.getInsignias().contains(insigniaColaborador), "El donante debe haber recibido la insignia");

        // Assert: Efectos a nivel Categoría (Acá entra en juego el Factory)
        assertNotEquals(categoriaAntesDelRegistro, donante.getCategoria(), "La instancia de categoría tuvo que cambiar");

        // Verificamos que efectivamente subió a SOSTENEDOR y la factory le inyectó las misiones correctas
        // (Asumiendo que agregás un getCategoria() o getTipo() en tu clase CategoriaDonante para poder testearlo)
        assertEquals(TipoCategoria.SOSTENEDOR, donante.getCategoria().getCategoria(), "El tipo de categoría ahora debe ser SOSTENEDOR");

        // Verificamos que la nueva categoría arrancó con la misión de Sostenedor que seteamos en el Factory
        assertEquals(0.0, donante.getCategoria().getProgresoMisionActual(), "El progreso en la nueva categoría debe arrancar en 0");
    }
}