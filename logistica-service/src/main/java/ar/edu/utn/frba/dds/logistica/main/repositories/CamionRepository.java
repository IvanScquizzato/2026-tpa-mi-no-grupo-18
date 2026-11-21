package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;

public interface CamionRepository {
    List<Camion> findAll();
    Optional<Camion> findById(ObjectId id);
    Optional<Camion> findById(String id);
    Optional<Camion> findByIdUsuario(Long idUsuario);
    Optional<Camion> findByEntrega(Entrega entrega);
    String guardar(Camion camion);
    void eliminar(ObjectId id);
    void eliminar(String id);
    void deleteAll();
}
