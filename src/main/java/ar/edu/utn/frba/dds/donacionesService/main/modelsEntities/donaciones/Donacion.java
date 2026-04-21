package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.awt.image.BufferedImage;
import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private String descripcionDeDonacion;
    private String descripcionDeBien;
    private BufferedImage imagen;
    private Number cantidad;
    private Date vencimiento = null;
    private Subcategoria subcategoria;
    private EstadoDonacion estado = new EstadoEnDeposito();
    private Boolean usado = null;

    public Donacion(Subcategoria subcategoria, Number cantidad) {
        this.subcategoria = subcategoria;
        this.cantidad = cantidad;
    }

    public void cambiarEstado(EstadoDonacion estado){
        this.estado = estado;
    }
}
