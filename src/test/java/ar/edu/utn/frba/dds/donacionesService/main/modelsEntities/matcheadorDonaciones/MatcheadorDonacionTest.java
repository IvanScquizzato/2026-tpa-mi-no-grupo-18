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
        // Nota: Asegurarse de tener Equals y HashCode por ID en EntidadBeneficiaria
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
        // Simulamos que el Algoritmo 1 elige a las entidades A y B
        AlgoritmoDeSeleccion algoritmo1 = (donacion, entidades) -> List.of(entidadA, entidadB);
        
        // Simulamos que el Algoritmo 2 elige a las entidades B y C
        AlgoritmoDeSeleccion algoritmo2 = (donacion, entidades) -> List.of(entidadB, entidadC);

        MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(algoritmo1, algoritmo2));

        // Ejecutamos
        List<EntidadBeneficiaria> resultado = matcheador.seleccionarEntidad(donacionPrueba, List.of(entidadA, entidadB, entidadC));

        // Verificamos que SOLO devuelva la Entidad B (que está en ambas listas)
        assertEquals(1, resultado.size());
        assertEquals(entidadB.getId(), resultado.get(0).getId());
    }

    @Test
    @DisplayName("El Matcheador debe unir las listas sin duplicados si no hay intersección")
    void testMatcheadorSinInterseccion() {
        // Simulamos que no coinciden en nada
        AlgoritmoDeSeleccion algoritmo1 = (donacion, entidades) -> List.of(entidadA);
        AlgoritmoDeSeleccion algoritmo2 = (donacion, entidades) -> List.of(entidadC);

        MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(algoritmo1, algoritmo2));

        // Ejecutamos
        List<EntidadBeneficiaria> resultado = matcheador.seleccionarEntidad(donacionPrueba, List.of(entidadA, entidadB, entidadC));

        // Verificamos que devuelva la unión (A y C)
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().anyMatch(e -> e.getId().equals(1L)));
        assertTrue(resultado.stream().anyMatch(e -> e.getId().equals(3L)));
    }

    @Test
    @DisplayName("Compatibilidad Semántica debe encontrar la entidad con la subcategoría y unidad correcta")
    void testCompatibilidadSemanticaFiltro() {
        // Configuramos una necesidad que matchea perfecto
        Necesidad nA = new Necesidad();
        nA.setSubcategoria(new Subcategoria("Alimentos", null));
        nA.setUnidadDeMedida("KG");
        nA.setCantidad(10);
        entidadA.agregarNecesidad(nA);

        // Configuramos una necesidad que NO matchea por subcategoría
        Necesidad nB = new Necesidad();
        nB.setSubcategoria(new Subcategoria("Ropa", null));
        nB.setUnidadDeMedida("KG");
        nB.setCantidad(10);
        entidadB.agregarNecesidad(nB);

        CompatibilidadSemantica algoritmo = new CompatibilidadSemantica();
        List<EntidadBeneficiaria> resultado = algoritmo.aplicarCriterioDeSelecion(donacionPrueba, List.of(entidadA, entidadB));

        assertEquals(1, resultado.size());
        assertEquals(entidadA.getId(), resultado.get(0).getId());
    }
}
