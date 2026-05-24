package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.matcheadorDonaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.impl.CompatibilidadSemantica;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatcheadorDonacionTest {

    private EntidadBeneficiaria entidadA;
    private EntidadBeneficiaria entidadB;
    private EntidadBeneficiaria entidadC;
    private Donacion donacionPrueba;

    @BeforeEach
    void setUp() {
        // Inicializamos entidades de prueba con IDs distintos
        entidadA = new EntidadBeneficiaria(); entidadA.setId(1L); entidadA.setRazonSocial("Entidad A");
        entidadB = new EntidadBeneficiaria(); entidadB.setId(2L); entidadB.setRazonSocial("Entidad B");
        entidadC = new EntidadBeneficiaria(); entidadC.setId(3L); entidadC.setRazonSocial("Entidad C");
        
        donacionPrueba = new Donacion();
        donacionPrueba.setSubcategoria("Alimentos");
        Bien bien = new Bien();
        bien.setCantidad(10);
        bien.setUnidadDeMedida("KG");
        donacionPrueba.agregarBien(bien);
    }

    @Test
    @DisplayName("El Matcheador debe devolver solo la intersección si ambos algoritmos coinciden en una entidad")
    void testMatcheadorConInterseccion() {
        System.out.println("\n--- Test: Intersección ---");
        AlgoritmoDeSeleccion algoritmo1 = (donacion, entidades) -> List.of(entidadA, entidadB);
        AlgoritmoDeSeleccion algoritmo2 = (donacion, entidades) -> List.of(entidadB, entidadC);

        MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(algoritmo1, algoritmo2));
        MatcheoSugerido resultado = matcheador.seleccionarEntidad(donacionPrueba, List.of(entidadA, entidadB, entidadC));

        System.out.println("Entidades sugeridas (Intersección): " + resultado.getEntidadesSugeridas().stream().map(EntidadBeneficiaria::getRazonSocial).toList());
        
        assertEquals(1, resultado.getEntidadesSugeridas().size());
        assertEquals(entidadB.getId(), resultado.getEntidadesSugeridas().get(0).getId());
    }

    @Test
    @DisplayName("El Matcheador debe unir las listas sin duplicados si no hay intersección")
    void testMatcheadorSinInterseccion() {
        System.out.println("\n--- Test: Unión (Sin Intersección) ---");
        AlgoritmoDeSeleccion algoritmo1 = (donacion, entidades) -> List.of(entidadA);
        AlgoritmoDeSeleccion algoritmo2 = (donacion, entidades) -> List.of(entidadC);

        MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(algoritmo1, algoritmo2));
        MatcheoSugerido resultado = matcheador.seleccionarEntidad(donacionPrueba, List.of(entidadA, entidadB, entidadC));

        System.out.println("Entidades sugeridas (Unión): " + resultado.getEntidadesSugeridas().stream().map(EntidadBeneficiaria::getRazonSocial).toList());

        assertEquals(2, resultado.getEntidadesSugeridas().size());
        assertTrue(resultado.getEntidadesSugeridas().stream().anyMatch(e -> e.getId().equals(1L)));
        assertTrue(resultado.getEntidadesSugeridas().stream().anyMatch(e -> e.getId().equals(3L)));
    }

    @Test
    @DisplayName("Compatibilidad Semántica debe encontrar la entidad con la subcategoría y unidad correcta")
    void testCompatibilidadSemanticaFiltro() {
        System.out.println("\n--- Test: Compatibilidad Semántica ---");
        Necesidad nA = new Necesidad();
        nA.setSubcategoria(new Subcategoria("Alimentos", null));
        nA.setUnidadDeMedida("KG");
        nA.setCantidad(10);
        entidadA.agregarNecesidad(nA);

        Necesidad nB = new Necesidad();
        nB.setSubcategoria(new Subcategoria("Ropa", null));
        nB.setUnidadDeMedida("KG");
        nB.setCantidad(10);
        entidadB.agregarNecesidad(nB);

        CompatibilidadSemantica algoritmo = new CompatibilidadSemantica();
        List<EntidadBeneficiaria> resultado = algoritmo.aplicarCriterioDeSelecion(donacionPrueba, List.of(entidadA, entidadB));

        System.out.println("Entidades compatibles encontradas: " + resultado.stream().map(EntidadBeneficiaria::getRazonSocial).toList());

        assertEquals(1, resultado.size());
        assertEquals(entidadA.getId(), resultado.get(0).getId());
    }
}
