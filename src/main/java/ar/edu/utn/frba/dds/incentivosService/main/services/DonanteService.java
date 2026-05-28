package ar.edu.utn.frba.dds.incentivosService.main.services;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;

import java.util.List;
import java.util.Optional;

public interface DonanteService {
    Donante agregarDonante(CrearDonanteRequest donante);
    Optional<Donante> findById(Long id);
    Donante guardarDonante(Donante donante);
    List<Donante> findAll();
}
