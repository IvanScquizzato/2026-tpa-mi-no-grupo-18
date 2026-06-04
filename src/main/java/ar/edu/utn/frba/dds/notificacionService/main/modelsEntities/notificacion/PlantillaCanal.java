package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion;


import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantillaCanal {
  private String asunto;
  private String cuerpo;
  private String remitente;
  private String imagenUrl;
  private String videoUrl;
  private String audioUrl;
  private List<ArchivoAdjunto> archivosAdjuntos;
  private LocalDateTime fechaEnvio;
  private TipoDeContacto canal;
  private String nombrePlantilla;
  private Map<String, String> variables = new HashMap<>();

  public Map<String, String> getVariables() {
    if (this.variables == null) {
      this.variables = new HashMap<>();
    }
    return this.variables;
  }

  public String getVariablesAsJson() {
    try {
      return new ObjectMapper().writeValueAsString(this.getVariables());
    } catch (Exception e) {
      return "{}";
    }
  }
}
