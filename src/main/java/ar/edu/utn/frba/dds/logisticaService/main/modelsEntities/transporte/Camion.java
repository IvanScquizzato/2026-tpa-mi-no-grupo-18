package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Camion {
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

    @Setter(AccessLevel.NONE)
    private List<Ruta> rutas = new ArrayList<>();

    public void agregarRuta(Ruta ruta) {
        this.rutas.add(ruta);
    }
}
