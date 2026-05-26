package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SegmentadorDeFormularioDonacionTest {

    private SegmentadorDeFormularioDonacion segmentador;
    private Subcategoria leche;
    private Subcategoria ropa;

    @BeforeEach
    void setUp() {
        segmentador = new SegmentadorDeFormularioDonacion();
        leche = new Subcategoria();
        leche.setNombre("Leche");
        
        ropa = new Subcategoria();
        ropa.setNombre("Ropa");
    }

    @Test
    @DisplayName("Debe separar bienes de distintas subcategorías en donaciones diferentes")
    void testSegmentarPorSubcategoria() {
        System.out.println("\n--- Ejecutando: testSegmentarPorSubcategoria ---");
        Bien lecheBien = crearBien("Leche entera", leche, null);
        Bien remera = crearBien("Remera", ropa, null);

        List<Donacion> resultado = segmentador.segmentar(List.of(lecheBien, remera));
        System.out.println("Donaciones generadas: " + resultado.size());
        resultado.forEach(d -> System.out.println(" - Donación de subcategoría: " + d.getSubcategoria()));

        assertEquals(2, resultado.size(), "Deberían generarse 2 donaciones");
        assertTrue(resultado.stream().anyMatch(d -> d.getSubcategoria().getNombre().equals("Leche")));
        assertTrue(resultado.stream().anyMatch(d -> d.getSubcategoria().getNombre().equals("Ropa")));
    }

    @Test
    @DisplayName("Debe separar bienes de la misma subcategoría pero distinta fecha de vencimiento")
    void testSegmentarPorVencimiento() {
        System.out.println("\n--- Ejecutando: testSegmentarPorVencimiento ---");
        LocalDate hoy = LocalDate.now();
        LocalDate manana = hoy.plusDays(1);

        Bien lecheVenceHoy = crearBien("Leche A", leche, hoy);
        Bien lecheVenceManana = crearBien("Leche B", leche, manana);

        List<Donacion> resultado = segmentador.segmentar(List.of(lecheVenceHoy, lecheVenceManana));
        System.out.println("Bienes con fechas: " + hoy + " y " + manana);
        System.out.println("Donaciones generadas: " + resultado.size());

        assertEquals(2, resultado.size(), "Deberían generarse 2 donaciones por tener distintos vencimientos");
    }

    @Test
    @DisplayName("Debe agrupar bienes con la misma subcategoría y el mismo vencimiento")
    void testAgruparBienesIguales() {
        System.out.println("\n--- Ejecutando: testAgruparBienesIguales ---");
        LocalDate fecha = LocalDate.of(2026, 12, 31);
        
        Bien fideos1 = crearBien("Leche A", leche, fecha);
        Bien fideos2 = crearBien("Leche B", leche, fecha);

        List<Donacion> resultado = segmentador.segmentar(List.of(fideos1, fideos2));
        System.out.println("Donaciones generadas: " + resultado.size());
        if(!resultado.isEmpty()) {
            System.out.println("Cantidad de bienes en la donación: " + resultado.get(0).getBienes().size());
        }

        assertEquals(1, resultado.size(), "Debería haber una sola donación");
        assertEquals(2, resultado.get(0).getBienes().size(), "La donación debería contener ambos bienes");
    }

    @Test
    @DisplayName("Las donaciones generadas deben iniciar en estado DEPOSITO")
    void testEstadoInicial() {
        System.out.println("\n--- Ejecutando: testEstadoInicial ---");
        Bien lecheBien = crearBien("Leche entera", leche, null);

        List<Donacion> resultado = segmentador.segmentar(List.of(lecheBien));
        Donacion donacion = resultado.get(0);
        TipoDeEstado estado = donacion.getEstadosDeDonaciones().get(0).getTipo();
        System.out.println("Estado inicial detectado: " + estado);

        assertEquals(1, donacion.getEstadosDeDonaciones().size());
        assertEquals(TipoDeEstado.DEPOSITO, estado);
    }

    private Bien crearBien(String nombre, Subcategoria subcat, LocalDate vencimiento) {
        Bien bien = new Bien();
        bien.setNombre(nombre);
        bien.setSubcategoria(subcat);
        bien.setFechaVencimiento(vencimiento);
        bien.setCantidad(1.00);
        return bien;
    }
}
