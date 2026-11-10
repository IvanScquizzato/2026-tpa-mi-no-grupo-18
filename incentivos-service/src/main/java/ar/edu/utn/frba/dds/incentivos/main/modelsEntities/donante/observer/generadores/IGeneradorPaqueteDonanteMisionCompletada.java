package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.Paquete;
import java.util.Optional;

public interface IGeneradorPaqueteDonanteMisionCompletada {
  public Optional<Paquete> generarPaqueteSiCorresponde(MisionCompletadaEvento misionCompletadaEvento);
}
