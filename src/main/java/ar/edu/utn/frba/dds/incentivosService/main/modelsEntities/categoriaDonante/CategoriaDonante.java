package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;
import lombok.Getter;

import java.util.List;

public class CategoriaDonante {
    Donante donante;
    @Getter
    TipoCategoria categoria;
    List<Mision> misiones;
    Integer indexMisionActual;

    public CategoriaDonante(Integer indexMisionActual, List<Mision> misiones, TipoCategoria categoria, Donante donante) {
        this.indexMisionActual = indexMisionActual;
        this.misiones = misiones;
        this.categoria = categoria;
        this.donante = donante;
    }

    private Mision getMisionActual(){
        return this.misiones.get(indexMisionActual);
    }

    public void registrarDonacion(Donacion donacion){
        if(!this.estaCompleta()) {
            this.getMisionActual().registrarDonacion(donacion);
            this.completarMisionSiEstaCompleta();
        }
    }
    public void completarMisionSiEstaCompleta(){
        if (this.getMisionActual().estaCompleta()) {
            this.completarMisionActual();
            if (this.estaCompleta()) {
                this.completar();
            }
        }
    }
    public Double getProgresoMisionActual(){
        return this.misiones.get(indexMisionActual).progreso();
    }

    private void completarMisionActual(){
        this.getMisionActual().completar();
        this.donante.agregarMisionCompletada(this.getMisionActual());
        this.donante.otorgarInsignia(this.getMisionActual().getInsignia());
        this.indexMisionActual++;
    }

    private Boolean estaCompleta(){
        return this.indexMisionActual >= this.misiones.size();
    }

    private void completar(){
        if (this.categoria == TipoCategoria.TRANSFORMADOR) return;
        this.donante.setCategoria(FactoryCategoriaDonante.crearCategoriaDonante(this.donante,
                switch (this.categoria){
                    case COLABORADOR -> TipoCategoria.SOSTENEDOR;
                    case SOSTENEDOR -> TipoCategoria.TRANSFORMADOR;
                    default -> throw new IllegalStateException("Unexpected value: " + this.categoria);
                }));
    }
}
