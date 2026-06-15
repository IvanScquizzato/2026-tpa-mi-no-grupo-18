package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.donacionesService.main.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepositoryImpl implements CamionRepository {
    private final List<Camion> camiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<Camion> findAll() {
        return new ArrayList<>(camiones);
    }

    @Override
    public Optional<Camion> findById(Long id) {
        return camiones.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Long guardar(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(generadorId.siguiente());
            camiones.add(camion);
        } else {
            this.findById(camion.getId()).ifPresent(c -> {
                camiones.remove(c);
                camiones.add(camion);
            });
        }
        return camion.getId();
    }

    @Override
    public void eliminar(Long id) {
        camiones.removeIf(c -> c.getId().equals(id));
    }
}
