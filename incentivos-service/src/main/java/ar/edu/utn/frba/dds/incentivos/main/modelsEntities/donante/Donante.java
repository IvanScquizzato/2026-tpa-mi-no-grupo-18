package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Data
public class Donante {
    @Getter @Setter private Long id;
    private List<Donacion> donaciones = new ArrayList<>();
    private CategoriaDonante categoria;
    private List<Insignia> insignias = new ArrayList<>();
    private List<MisionCompletada> misionesCompletadas = new ArrayList<>();
    private Mision misionActual;
    private List<CategoriaCompletada> categoriasCompletadas = new ArrayList<>();
    private ProgresoMision progresoMisionActual;
    private List<MedioDeContacto> medioContacto = new ArrayList<>();
    private LocalDate fechaInicioMisionActual = LocalDate.now();
    private Integer cantidadDeEntidadesQueAyudo;

    public void registrarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void completarMisionSiCompletada() {
        if (this.misionActual != null) {
            this.progresoMisionActual = this.misionActual.calcularProgreso(this);
            if (this.progresoMisionActual.getProgreso() >= 100.0) {
                this.misionActual.completar(this);
            }
        }
    }

    public ProgresoMision getProgresoMisionActual() {
        return this.progresoMisionActual;
    }

    public Integer getTotalEntidadesBeneficiarias() {
        return new HashSet<>(this.donaciones.stream().map(Donacion::getNombreDeLaEntidadQueRecibe).toList()).size();
    }

    public List<Donacion> getDonacionesPorPeriodo(LocalDate fecha1, LocalDate fecha2) {
        return this.donaciones.stream().filter(d ->
                d.getFecha().isBefore(fecha2) && d.getFecha().isAfter(fecha1)).toList();
    }

    public void otorgarInsignia(Insignia insignia) {
        this.insignias.add(insignia);
    }

    public void agregarMisionCompletada(MisionCompletada misionCompletada) {
        this.misionesCompletadas.add(misionCompletada);
    }

    public void agregarMisionCompletada(Mision mision) {
        MisionCompletada completada = new MisionCompletada(
            mision.getInsignia(),
            LocalDate.now(),
            mision.getNombre(),
            mision.getCategoria()
        );
        this.misionesCompletadas.add(completada);
    }

    public LocalDate getFechaDelInicioMisionActual() {
        return this.fechaInicioMisionActual;
    }

    public void cambiarMisionActual(Mision nuevaMision) {
        if (this.misionActual != null) {
            this.agregarMisionCompletada(this.misionActual);
        }

        Mision misionAnterior = this.misionActual;
        this.misionActual = nuevaMision;
        this.fechaInicioMisionActual = LocalDate.now();

        if (nuevaMision != null) {
            this.progresoMisionActual = nuevaMision.calcularProgreso(this);
        } else {
            this.progresoMisionActual = null;
        }

        if (nuevaMision != null) {
            CategoriaDonante catNueva = nuevaMision.getCategoria();
            CategoriaDonante catAnt = (misionAnterior != null) ? misionAnterior.getCategoria() : null;

            boolean diferentes;
            if (catNueva == null && catAnt == null) {
                diferentes = false;
            } else if (catNueva == null || catAnt == null) {
                diferentes = true;
            } else {
                diferentes = !catNueva.equals(catAnt);
            }

            if (misionAnterior == null || diferentes) {
                if (misionAnterior != null && catAnt != null) {
                    this.categoriasCompletadas.add(new CategoriaCompletada(catAnt, LocalDate.now()));
                }
                if (catNueva != null) {
                    this.categoria = catNueva;
                }
            }
        } else {
            if (misionAnterior != null && misionAnterior.getCategoria() != null) {
                this.categoriasCompletadas.add(new CategoriaCompletada(misionAnterior.getCategoria(), LocalDate.now()));
            }
        }
    }
}
