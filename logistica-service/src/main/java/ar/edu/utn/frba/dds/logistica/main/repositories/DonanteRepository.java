package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.Donante;
import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
    Long guardar(Donante donante);
    Optional<Donante> findById(Long id);
    Optional<Donante> findByIdDonanteDonacionesService(Long idDonanteDonacionesService);
    List<Donante> findAll();
    void eliminar(Long id);
}
