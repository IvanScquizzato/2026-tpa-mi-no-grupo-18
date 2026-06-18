package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    public List<Donacion> findAll();
    public Optional<Donacion> findById(Long id);
    public List<Donacion> findByIdOwner(Long idOwner);
    public Long guardar(Donacion donacion);
    public void eliminarDonacion(Long id);
}
