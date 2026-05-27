package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivoAdjunto {
  private String nombreArchivo;
  private String tipoArchivo;
  private Double tamanioArchivo;
}
