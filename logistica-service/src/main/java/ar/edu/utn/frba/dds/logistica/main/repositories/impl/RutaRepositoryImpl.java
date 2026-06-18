package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.repositories.RutaRepository;
import ar.edu.utn.frba.dds.common.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RutaRepositoryImpl implements RutaRepository {
    private final List<Ruta> rutas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Long guardar(Ruta ruta) {
        if (ruta.getId() == null) {
            ruta.setId(generadorId.siguiente());
            rutas.add(ruta);
        } else {
            eliminar(ruta.getId());
            rutas.add(ruta);
        }
        return ruta.getId();
    }

    @Override
    public Optional<Ruta> findById(Long id) {
        return rutas.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    @Override
    public List<Ruta> findAll() {
        return new ArrayList<>(rutas);
    }

    @Override
    public void eliminar(Long id) {
        rutas.removeIf(r -> r.getId().equals(id));
    }
}
