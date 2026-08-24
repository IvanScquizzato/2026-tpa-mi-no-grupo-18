package ar.edu.utn.frba.dds.incentivos.main.services;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;

public interface PaqueteService {
  void enviarPaquetes();
  void guardarPaquete(IPaquete paquete);
}
