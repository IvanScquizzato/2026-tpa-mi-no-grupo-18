package ar.edu.utn.frba.dds.logisticaService.main.repositories;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public interface DonacionRepository {
    List<Donacion> findAll();
    Optional<Donacion> findById(Long id);
    void guardar(Donacion donacion);
    void eliminar(Long id);
    void modificarTodos(Consumer<Donacion> accion);
}
