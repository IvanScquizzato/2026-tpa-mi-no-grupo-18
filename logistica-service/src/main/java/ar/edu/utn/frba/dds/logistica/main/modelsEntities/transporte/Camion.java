package ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity("camiones")
public class Camion {
    @Id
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
    @Reference(lazy = true)
    private List<Ruta> rutas = new ArrayList<>();

    public void agregarRuta(Ruta ruta) {
        this.rutas.add(ruta);
    }
}
