package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteEventoObserver;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteObserverFactory;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.CategoriaCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.MisionCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@NoArgsConstructor
@Data
public class Donante {
    DonanteEventoObserver observer;
    @Getter @Setter private Long id;

    private String nombreUsuario;
    private List<Donacion> donaciones =new ArrayList<>();

    private CategoriaDonante categoria;

    private List<Insignia> insignias = new ArrayList<>();
    private List<MisionCompletada> misionesCompletadas = new ArrayList<>();

    private Mision misionActual;
    private List<CategoriaCompletada> categoriasCompletadas = new ArrayList<>();
    private ProgresoMision progresoMisionActual;
    private List<MedioDeContacto> medioContacto = new ArrayList<>();
    private LocalDate fechaInicioMisionActual = LocalDate.now();

    public Donante(DonanteObserverFactory observerFactory, Long id, Mision misionActual, List<MedioDeContacto> medioContacto, String nombreUsuario) {
        this.observer = observerFactory.generar(this);
        this.id = id;
        this.donaciones = new ArrayList<>();
        this.insignias = new ArrayList<>();
        this.misionesCompletadas = new ArrayList<>();
        this.misionActual = misionActual;
        this.categoria = misionActual.getCategoria();
        this.categoriasCompletadas = new ArrayList<>();
        this.progresoMisionActual = null;
        this.medioContacto = medioContacto;
        this.fechaInicioMisionActual = LocalDate.now();
        this.nombreUsuario = nombreUsuario;
    }
    public Integer getCantidadDonaciones(){
        return donaciones.size();
    }
    public void registrarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void completarMisionSiCompletadaYGenerarNotificaciones() {
        if (this.misionActual != null) {
            this.progresoMisionActual = this.misionActual.calcularProgreso(this);
            if (this.progresoMisionActual.getProgreso() >= 100.0) {
                this.misionActual.completar(this);
            }
        }
    }
    public void recalcularProgreso(){
        this.setProgresoMisionActual(misionActual.calcularProgreso(this));
    }
    public ProgresoMision getProgresoMisionActual() {
        return this.progresoMisionActual;
    }

    public Integer getTotalEntidadesBeneficiariasQueRecibieron() {
        return new HashSet<>(this.donaciones.stream().filter(Donacion::getFueRecibida).map(Donacion::getEntidadBeneficiariaId).toList()).size();
    }

    public Integer getDonacionesEnPeriodo(YearMonth periodo) {
        return (int) this.donaciones.stream().filter(d ->
                YearMonth.from(d.getFechaDeCreacion()).equals(periodo)).count();
    }
    public Optional<Donacion> obtenerPrimeraDonacion(){
        return donaciones.stream().min(Comparator.comparing(Donacion::getFechaDeCreacion));
    }
    public Optional<Donacion> obtenerUltimaDonacion(){
        return donaciones.stream().max(Comparator.comparing(Donacion::getFechaDeCreacion));
    }
    public void otorgarInsignia(Insignia insignia) {
        this.insignias.add(insignia);
    }


    public void agregarMisionCompletada(Mision mision) {
        MisionCompletada completada = new MisionCompletada(
            mision.getInsignia(),
            LocalDate.now(),
            mision.getNombre(),
            mision.getCategoria()
        );
        this.misionesCompletadas.add(completada);
        if (this.observer !=null){
            observer.notificarMisionCompletada(new MisionCompletadaEvento(this, completada, mision.getMisionSiguiente(), mision.getInsignia()));
        }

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
                    this.agregarCategoriaCompletada(new CategoriaCompletada(catAnt, LocalDate.now()), (catNueva != null ? catNueva:this.getCategoria()));
                }
                if (catNueva != null) {
                    this.categoria = catNueva;
                }
            }
        } else {
            if (misionAnterior != null && misionAnterior.getCategoria() != null) {
                this.agregarCategoriaCompletada(new CategoriaCompletada(misionAnterior.getCategoria(), LocalDate.now()),this.getCategoria());
            }
        }
    }
    private void agregarCategoriaCompletada(CategoriaCompletada categoriaCompletada, CategoriaDonante categoriaNueva){
        this.categoriasCompletadas.add(categoriaCompletada);
        if(this.observer !=null){
            observer.notificarCategoriaCompletada(new CategoriaCompletadaEvento(this, categoriaCompletada, categoriaNueva));
        }
    }
    public void reiniciarMision(){
        this.setFechaInicioMisionActual(LocalDate.now());
        this.recalcularProgreso();
    }
    public Boolean donoEnMes(YearMonth mes){
        return this.getDonaciones().stream().anyMatch( donacion -> YearMonth.from(donacion.getFechaDeCreacion()).equals(mes));
    }
}
