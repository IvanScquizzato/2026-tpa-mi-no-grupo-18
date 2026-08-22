package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaObtenidaRequest;
import ar.edu.utn.frba.dds.incentivos.main.infrastructure.difusionInsignias.DifusionAdapter;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DifusionService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DifusionServiceImpl implements DifusionService {

  @Autowired
  private DifusionAdapter difusionAdapter;

  @Autowired
  private MensajeDifusionRepository repository;
  

  // Ciclo de vida del mensaje de obtencion de insignia
  public void difundirMensajeObtencionInsignia(InsigniaObtenidaRequest insigniaObtenida) {
    MensajeDifusion mensaje = new MensajeDifusion(insigniaObtenida.nombreUsuario(),
        insigniaObtenida.nombreInsignia(), insigniaObtenida.tipoMision());

    mensaje.difundir(difusionAdapter);

    repository.guardarMensaje(mensaje);
  }

  public void tratarPendientes(){
    List<MensajeDifusion> mensajesPendientes = repository.obtenerMensajesPendientes();
    if (!mensajesPendientes.isEmpty()) {
      System.out.println("[WORKER] Procesando " + mensajesPendientes.size() + " mensajes pendientes...");
      for (MensajeDifusion mensaje : mensajesPendientes) {
        mensaje.difundir(difusionAdapter);
      }
    } else {
      System.out.println("[WORKER] No hay mensajes pendientes para procesar");
    }
  }
}
