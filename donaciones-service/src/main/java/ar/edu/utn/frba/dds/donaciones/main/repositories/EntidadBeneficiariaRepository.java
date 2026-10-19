package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, Long> {
    Optional<EntidadBeneficiaria> findByRazonSocial(String razonSocial);
    Optional<EntidadBeneficiaria> findByIdUsuarioAuth(Long idUsuario);
}
