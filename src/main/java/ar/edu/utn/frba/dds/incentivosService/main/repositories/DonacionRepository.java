package ar.edu.utn.frba.dds.incentivosService.main.repositories;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    Optional<Donacion> findById(Long id);
    void guardar(Donacion donacion);
    List<Donacion> findAll();
    void actualizar(Donacion donacion);
    List<Donacion> findAllByUserId(Long idDonante);
}
