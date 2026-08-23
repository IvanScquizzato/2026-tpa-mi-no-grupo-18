package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    List<Categoria> findAll();
    Optional<Categoria> findById(Long id);
    Optional<Categoria> findByNombre(String nombre);
    Long guardar(Categoria categoria);
    void eliminar(Long id);
}
