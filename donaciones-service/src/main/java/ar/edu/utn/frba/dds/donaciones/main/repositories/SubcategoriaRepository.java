package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;

import java.util.List;
import java.util.Optional;

public interface SubcategoriaRepository {
    List<Subcategoria> findAll();
    Optional<Subcategoria> findById(Long id);
    Optional<Subcategoria> findByNombre(String nombre);
    List<Subcategoria> findByCategoriaId(Long categoriaId);
    Long guardar(Subcategoria subcategoria);
    void eliminar(Long id);
}
