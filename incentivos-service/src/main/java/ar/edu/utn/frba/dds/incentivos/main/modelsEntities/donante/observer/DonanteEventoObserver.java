package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.CategoriaCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.IGeneradorPaqueteDonanteCategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.IGeneradorPaqueteDonanteMisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.MisionCompletadaEvento;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DonanteEventoObserver {
  private static final Logger log = LoggerFactory.getLogger(DonanteEventoObserver.class);
  Donante donante;

  List<IGeneradorPaqueteDonanteCategoriaCompletada> generadoresCategoriaCompletada;
  List<IGeneradorPaqueteDonanteMisionCompletada> generadoresMisionCompletada;

  public DonanteEventoObserver(Donante donante, List<IGeneradorPaqueteDonanteCategoriaCompletada> generadoresCategoriaCompletada, List<IGeneradorPaqueteDonanteMisionCompletada> generadoresMisionCompletada) {
    this.donante = donante;
    this.generadoresCategoriaCompletada = generadoresCategoriaCompletada;
    this.generadoresMisionCompletada = generadoresMisionCompletada;
  }

  public void notificarCategoriaCompletada(CategoriaCompletadaEvento categoriaCompletadaEvento){
    int antes = this.donante.getPaquetesPendientes().size();
    generadoresCategoriaCompletada.forEach(generador ->
        {
            generador.generarPaqueteSiCorresponde(categoriaCompletadaEvento).ifPresent( p ->this.donante.getPaquetesPendientes().add(p));
        }
    );
    log.debug("[Flujo 8] Observer de categoría completada encoló {} paquete(s) saliente(s) para donanteId={} ('{}').",
        this.donante.getPaquetesPendientes().size() - antes, this.donante.getId(), this.donante.getNombreUsuario());
  }
  public void notificarMisionCompletada(MisionCompletadaEvento misionCompletadaEvento){
    int antes = this.donante.getPaquetesPendientes().size();
    generadoresMisionCompletada.forEach(generador ->
        {
          generador.generarPaqueteSiCorresponde(misionCompletadaEvento).ifPresent(p ->this.donante.getPaquetesPendientes().add(p));
        }
    );
    log.debug("[Flujo 8] Observer de misión completada encoló {} paquete(s) saliente(s) (notificación / difusión n8n) para donanteId={} ('{}').",
        this.donante.getPaquetesPendientes().size() - antes, this.donante.getId(), this.donante.getNombreUsuario());
  }
}
