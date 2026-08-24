package ar.edu.utn.frba.dds.incentivos.main.repositories;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import java.util.List;

public interface PaqueteRepository {
  List<IPaquete> findAllNoEnviados();
  void guardar(IPaquete paquete);
  void eliminar(IPaquete paquete);
}
