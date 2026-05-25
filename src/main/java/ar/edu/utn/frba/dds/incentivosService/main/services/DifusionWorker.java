package ar.edu.utn.frba.dds.incentivosService.main.services;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;

import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DifusionWorker {

  @Autowired
  private MensajeDifusionRepository repository;

  @Scheduled(fixedDelay = 60000) // Ejecuta cada 60 segundos
  public void procesarMensajesPendientes() {
    List<MensajeDifusion> mensajesPendientes = repository.obtenerMensajesPendientes();
    if (!mensajesPendientes.isEmpty()) {
      System.out.println("[WORKER] Procesando " + mensajesPendientes.size() + " mensajes pendientes...");
      for (MensajeDifusion mensaje : mensajesPendientes) {
        try {
          // Simulo el envio de mensaje
          // Aca en realidad tendria que ir el post hacie n8n
          System.out.println("[WORKER] Enviando a n8n insignia " + mensaje.getNombreInsignia() + " al usuario "
              + mensaje.getNombreUsuario());

          // Si el envio es exitoso, actualizo el estado del mensaje
          mensaje.setEstado(MensajeDifusion.EstadoMensaje.ENVIADO);
          System.out.println("[WORKER] Mensaje enviado exitosamente");
        } catch (Exception e) {
          // Si llega a fallar sumamos un intento
          mensaje.setCantidadDeIntentos(mensaje.getCantidadDeIntentos() + 1);
          System.out.println("[WORKER] Error al enviar mensaje");
        }
      }
    } else {
      System.out.println("[WORKER] No hay mensajes pendientes para procesar");
    }
  }
}
