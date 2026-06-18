package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.DonacionRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Repository
public class DonacionRepositoryImpl implements DonacionRepository {
    private final List<Donacion> donaciones = new ArrayList<>();

    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(donaciones);
    }

    @Override
    public Optional<Donacion> findById(Long id) {
        return donaciones.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    @Override
    public void guardar(Donacion donacion) {
        this.findById(donacion.getId()).ifPresent(donaciones::remove);
        donaciones.add(donacion);
    }

    @Override
    public void eliminar(Long id) {
        donaciones.removeIf(d -> d.getId().equals(id));
    }

    @Override
    public void modificarTodos(Consumer<Donacion> accion) {
        donaciones.forEach(accion);
    }
}
