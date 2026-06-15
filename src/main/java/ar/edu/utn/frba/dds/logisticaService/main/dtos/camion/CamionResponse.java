package ar.edu.utn.frba.dds.logisticaService.main.dtos.camion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CamionResponse {
    private Long id;
    private String patente;
    private Double capacidadEnKg;
    private Double volumen;
    private Double altura;
    private Boolean estaEnDeposito;
    private String nombreChofer;
    private String direccion;
    private Double latitud;
    private Double longitud;
}
