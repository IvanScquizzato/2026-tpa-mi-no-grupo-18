package ar.edu.utn.frba.dds.donacionesService.main.repositories;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.matcheadorDonaciones.MatcheoSugerido;

import java.util.List;
import java.util.Optional;

public interface SugerenciaMatchRepository {
  public List<MatcheoSugerido> findAll();
  void guardar(MatcheoSugerido sugerencia);
  public Optional<MatcheoSugerido> findById(Long idMatcheo);
}
