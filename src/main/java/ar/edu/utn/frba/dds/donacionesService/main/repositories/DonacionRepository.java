package ar.edu.utn.frba.dds.donacionesService.main.repositories;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    public List<Donacion> findAll();
    public Optional<Donacion> findById(Long id);
    public List<Donacion> findByIdOwner(Long idOwner);
    public void guardar(Donacion donacion);
    public void eliminarDonacion(Long id);
}
