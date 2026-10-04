package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository extends JpaRepository<Donante, Long> {
  Optional<Donante> findByIdUsuarioAuth(Long idUsuarioAuth);
}
