package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class Mision {
    private String nombre;
    private Insignia insignia;
    @JsonIgnore
    private Mision misionAnterior;
    @JsonIgnore
    private Mision misionSiguiente;
    @JsonIgnore
    private CategoriaDonante categoria;
    @JsonIgnore
    private EstadoMision mision;

    public Mision(Insignia insignia) {
        this.insignia = insignia;
    }

    public Mision(String nombre, Insignia insignia, EstadoMision estadoMision) {
        this.nombre = nombre;
        this.insignia = insignia;
        this.mision = estadoMision;
    }

    public ProgresoMision calcularProgreso(Donante donante) {
        if (this.mision == null) {
            return new ProgresoMision(0.0, 0.0, 0.0);
        }
        return this.mision.calcularProgreso(donante);
    }

    public void completar(Donante donante) {
        donante.otorgarInsignia(this.insignia);
        donante.cambiarMisionActual(this.misionSiguiente);
    }

    public Boolean esDeRacha(){
        return false;
    }
}
