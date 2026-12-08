package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import dev.morphia.transactions.MorphiaSession;
import java.util.List;
import java.util.Optional;

public interface EntregaRepository {
    List<Entrega> findAll();
    Optional<Entrega> findById(Long id);
    Optional<Entrega> findById(Long id, MorphiaSession session);
    Optional<Entrega> findByCodigo(String codigo);
    Long guardar(Entrega entrega);
    Long guardar(Entrega entrega, MorphiaSession session);
    List<Entrega> findPendientes();
    void deleteAll();
}
