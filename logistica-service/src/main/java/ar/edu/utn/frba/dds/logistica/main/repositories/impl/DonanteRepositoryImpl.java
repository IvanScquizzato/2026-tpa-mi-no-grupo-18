package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.Donante;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DonanteRepositoryImpl implements DonanteRepository {
    private final List<Donante> donantes = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Long guardar(Donante donante) {
        if (donante.getId() == null) {
            donante.setId(idGenerator.getAndIncrement());
            donantes.add(donante);
        } else {
            eliminar(donante.getId());
            donantes.add(donante);
        }
        return donante.getId();
    }

    @Override
    public Optional<Donante> findById(Long id) {
        return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Donante> findByIdDonanteDonacionesService(Long idDonanteDonacionesService) {
        return donantes.stream()
                .filter(d -> idDonanteDonacionesService != null && idDonanteDonacionesService.equals(d.getIdDonanteDonacionesService()))
                .findFirst();
    }

    @Override
    public List<Donante> findAll() {
        return new ArrayList<>(donantes);
    }

    @Override
    public void eliminar(Long id) {
        donantes.removeIf(d -> d.getId().equals(id));
    }
}
