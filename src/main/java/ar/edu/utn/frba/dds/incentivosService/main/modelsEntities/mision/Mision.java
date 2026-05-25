package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public abstract class Mision {
    Insignia insignia;
    protected List<Donacion> donacionesParaEstaMision = new ArrayList<>();
    LocalDate fechaDeComplecion = null;

    public Mision(Insignia insignia) {
        this.insignia = insignia;
    }

    public void registrarDonacion(Donacion donacion){
        this.donacionesParaEstaMision.add(donacion);
    }

    public void completar(){
        this.fechaDeComplecion = LocalDate.now();
    }

    public Boolean estaCompleta(){
        return this.progreso() >=100;
    }

    public abstract Double progreso();
}
