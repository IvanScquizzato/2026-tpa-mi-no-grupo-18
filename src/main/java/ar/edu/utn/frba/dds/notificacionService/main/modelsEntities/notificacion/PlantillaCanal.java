package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion;


import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.TipoDeContacto;

import java.time.LocalDateTime;
import java.util.List;

public class PlantillaCanal {
  private String asunto;
  private String cuerpo;
  private String remitente;
  private String imagenUrl;
  private String videoUrl;
  private String audioUrl;
  private List<ArchivoAdjunto> archivosAdjuntos;
  private LocalDateTime fechaDeEnvio;
  private TipoDeContacto canal;
}
