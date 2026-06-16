package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntidadBeneficiariaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EntidadRepositoryImpl implements EntidadBeneficiariaRepository {
    private final List<EntidadBeneficiaria> entidades = new ArrayList<>();

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public Optional<EntidadBeneficiaria> findById(Long id) {
        return entidades.stream().filter(e -> e.getId() != null && e.getId().equals(id)).findFirst();
    }

    @Override
    public void guardar(EntidadBeneficiaria entidad) {
        entidades.add(entidad);
    }
}
