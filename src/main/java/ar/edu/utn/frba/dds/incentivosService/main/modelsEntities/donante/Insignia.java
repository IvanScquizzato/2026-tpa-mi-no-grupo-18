package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante;

import lombok.Getter;

@Getter
public class Insignia {
    String descripcion;

    public Insignia(String descripcion) {
        this.descripcion = descripcion;
    }
}
