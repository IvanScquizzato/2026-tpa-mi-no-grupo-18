package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Data
public class Donante {
    @Getter @Setter private Long id;
    List<Donacion> donaciones;
    CategoriaDonante categoria;
    List<Insignia> insignias;
    List<Mision> misionesCompletadas;

    public void registrarDonacion(Donacion donacion){
        donaciones.add(donacion);
        this.categoria.registrarDonacion(donacion);
    }

    public void completarMisionSiEstaCompleta(){
        this.categoria.completarMisionSiEstaCompleta();
    }

    public List<Donacion> getDonacionesPorPeriodo(LocalDate fecha1, LocalDate fecha2){
        return this.donaciones.stream().filter(d ->
                d.getFecha().isBefore(fecha2) && d.getFecha().isAfter(fecha1)).toList();
    }

    public Integer getTotalEntidadesBeneficiarias(){
        return new HashSet<>(this.donaciones.stream().map(Donacion::getEntidadBeneficiaria).toList()).size();
    }

    public Double getProgresoMisionActual(){
        return this.categoria.getProgresoMisionActual();
    }

    public void otorgarInsignia(Insignia insignia){
        this.insignias.add(insignia);
    }

    public void agregarMisionCompletada(Mision mision){
        this.misionesCompletadas.add(mision);
    }
}
