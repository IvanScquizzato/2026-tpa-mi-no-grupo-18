package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import lombok.Getter;

@Getter
public class Insignia {
    String descripcion;

    public Insignia(String descripcion) {
        this.descripcion = descripcion;
    }
}
