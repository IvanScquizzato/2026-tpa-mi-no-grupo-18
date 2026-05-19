package ar.edu.utn.frba.dds.donacionesService.main.repositories;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {

    public List<Donante> findAll();
    public Optional<Donante> findById(Long id);
    public void guardarDonante(Donante donante);
    public void eliminarDonante(Long id);
}
