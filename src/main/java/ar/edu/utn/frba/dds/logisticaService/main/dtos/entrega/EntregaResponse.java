package ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntregaResponse {
    private Long id;
    private String razonSocialEntidad;
    private String direccionEntidad;
    private Double latitud;
    private Double longitud;
    private Boolean fueRecibidoPorLaEntidad;
    private String estadoActual;
    private List<Long> donacionesIds;
}
