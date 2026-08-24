package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.generadoresMisionCompletada;


import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.IGeneradorPaqueteDonanteMisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.MisionCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N.PaqueteN8N;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class GeneradorPaqueteDonanteMisionCompletadaN8N implements IGeneradorPaqueteDonanteMisionCompletada {
  @Override
  public Optional<IPaquete> generarPaqueteSiCorresponde(MisionCompletadaEvento misionCompletadaEvento) {

    Map<String, String> body = new HashMap<>();

    body.put("nombreUsuario", misionCompletadaEvento.donante().getNombreUsuario());
    body.put("nombreInsignia", misionCompletadaEvento.insigniaOtorgada().getDescripcion());
    body.put("tipoMision", misionCompletadaEvento.misionActual().getNombre());

    return Optional.of(new PaqueteN8N(body));
  }
  public IPaquete generarPaqueteParaService(String nombreDonante, String descripcionInsigniaObtenida, String tipoMision){
    Map<String, String> body = new HashMap<>();

    body.put("nombreUsuario", nombreDonante);
    body.put("nombreInsignia", descripcionInsigniaObtenida);
    body.put("tipoMision", tipoMision);

    return new PaqueteN8N(body);
  }
}
