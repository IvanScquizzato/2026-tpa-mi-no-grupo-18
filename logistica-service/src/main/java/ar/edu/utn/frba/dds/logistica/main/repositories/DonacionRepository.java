package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import dev.morphia.transactions.MorphiaSession;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    List<Donacion> findAll();

    Optional<Donacion> findById(Long id);
    Optional<Donacion> findById(Long id, MorphiaSession session);
    List<Donacion> findAllById(List<Long> ids);
    void guardar(Donacion donacion);
    void guardar(Donacion donacion, MorphiaSession session);

    void eliminar(Long id);
    void eliminar(Long id, MorphiaSession session);
    void deleteAll();

}
