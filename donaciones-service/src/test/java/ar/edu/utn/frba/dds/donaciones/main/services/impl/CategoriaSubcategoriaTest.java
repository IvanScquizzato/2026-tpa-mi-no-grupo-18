package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.CategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.CategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.impl.CategoriaRepositoryImpl;
import ar.edu.utn.frba.dds.donaciones.main.repositories.impl.SubcategoriaRepositoryImpl;
import ar.edu.utn.frba.dds.donaciones.main.services.CategoriaService;
import ar.edu.utn.frba.dds.donaciones.main.services.SubcategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaSubcategoriaTest {

    private CategoriaRepository categoriaRepository;
    private SubcategoriaRepository subcategoriaRepository;
    private CategoriaService categoriaService;
    private SubcategoriaService subcategoriaService;

    @BeforeEach
    void setUp() {
        categoriaRepository = new CategoriaRepositoryImpl();
        subcategoriaRepository = new SubcategoriaRepositoryImpl();
        categoriaService = new CategoriaServiceImpl(categoriaRepository);
        subcategoriaService = new SubcategoriaServiceImpl(subcategoriaRepository, categoriaRepository);
    }

    @Test
    @DisplayName("Debe crear una categoría y recuperarla")
    void testCrearYRecuperarCategoria() {
        CategoriaResponse response = categoriaService.crear(new CategoriaRequest("Alimentos"));
        assertNotNull(response.id());
        assertEquals("Alimentos", response.nombre());

        CategoriaResponse recuperada = categoriaService.obtenerPorId(response.id());
        assertEquals("Alimentos", recuperada.nombre());
    }

    @Test
    @DisplayName("Debe crear una subcategoría asociada a una categoría con su unidad de medida")
    void testCrearSubcategoriaConUnidad() {
        CategoriaResponse cat = categoriaService.crear(new CategoriaRequest("Alimentos"));

        SubcategoriaResponse sub = subcategoriaService.crear(new SubcategoriaRequest("Arroz", cat.id(), "KG"));
        assertNotNull(sub.id());
        assertEquals("Arroz", sub.nombre());
        assertEquals("KG", sub.unidadDeMedida());
        assertEquals(cat.id(), sub.categoriaId());
        assertEquals("Alimentos", sub.categoriaNombre());

        List<SubcategoriaResponse> subcategoriasDeCat = subcategoriaService.obtenerPorCategoriaId(cat.id());
        assertEquals(1, subcategoriasDeCat.size());
        assertEquals("Arroz", subcategoriasDeCat.get(0).nombre());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando se busca una subcategoría inexistente")
    void testSubcategoriaInexistente() {
        assertThrows(ResourceNotFoundException.class, () -> subcategoriaService.buscarEntidadPorId(999L));
        assertThrows(ResourceNotFoundException.class, () -> subcategoriaService.buscarEntidadPorNombre("Inexistente"));
    }
}
