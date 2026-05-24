package ar.edu.utn.frba.dds.incentivosService.main.repositories;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class MensajeDifusionRepository {
  private final List<MensajeDifusion> mensajesEnMemoria = new ArrayList<>();

  public void guardarMensaje(MensajeDifusion mensaje) {
    mensajesEnMemoria.add(mensaje);
  }

  public List<MensajeDifusion> obtenerMensajesPendientes() {
    return mensajesEnMemoria.stream()
        .filter(m -> m.getEstado() == MensajeDifusion.EstadoMensaje.PENDIENTE)
        .collect(Collectors.toList());
  }
}
