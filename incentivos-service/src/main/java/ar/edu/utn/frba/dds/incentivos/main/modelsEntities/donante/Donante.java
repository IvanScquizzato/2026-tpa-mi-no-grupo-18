package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import ar.edu.utn.frba.dds.common.config.AppClock;
import com.fasterxml.jackson.annotation.JsonIgnore;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteEventoObserver;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteObserverFactory;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteObserverListener;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.CategoriaCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.MisionCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.Paquete;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity @Table(name = "donante")
@EntityListeners(DonanteObserverListener.class)
@NoArgsConstructor
@Data
public class Donante {
    private static final Logger log = LoggerFactory.getLogger(Donante.class);
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_donante")
    private Long id;

    @Column(name = "id_donante_donaciones_service", unique = true)
    private Long idDonanteDonacionesService;

    @Column(name = "id_usuario_auth", unique = true)
    private Long idUsuarioAuth;

    @Transient
    private DonanteEventoObserver observer;

    @Getter @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name="donante_id", referencedColumnName="id_donante")
    List<Paquete> paquetesPendientes = new ArrayList<>();

    @Column(name = "nombre_usuario")
    private String nombreUsuario;

    @JsonIgnore
    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Donacion> donaciones =new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", referencedColumnName = "id")
    private CategoriaDonante categoria;

    @Transient
    @Getter(AccessLevel.NONE)
    private List<Insignia> insignias = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "donante_id", referencedColumnName = "id_donante")
    private List<MisionCompletada> misionesCompletadas = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mision_actual_id", referencedColumnName = "id")
    private Mision misionActual;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "donante_id", referencedColumnName = "id_donante")
    private List<CategoriaCompletada> categoriasCompletadas = new ArrayList<>();

    @Embedded
    private ProgresoMision progresoMisionActual;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "donante_id", referencedColumnName = "id_donante")
    private List<MedioDeContacto> medioContacto = new ArrayList<>();

    @Column(name = "fecha_inicio_mision_actual")
    private LocalDate fechaInicioMisionActual = AppClock.now().toLocalDate();

    public Donante(DonanteObserverFactory observerFactory, Long idDonanteDonacionesService, Mision misionActual, List<MedioDeContacto> medioContacto, String nombreUsuario, Long idUsuarioAuth) {
        this.observer = observerFactory != null ? observerFactory.generar(this) : null;
        this.id = null;
        this.idDonanteDonacionesService = idDonanteDonacionesService;
        this.donaciones = new ArrayList<>();
        this.insignias = new ArrayList<>();
        this.misionesCompletadas = new ArrayList<>();
        this.misionActual = misionActual;
        this.categoria = misionActual != null ? misionActual.getCategoria() : null;
        this.categoriasCompletadas = new ArrayList<>();
        this.progresoMisionActual = null;
        this.medioContacto = medioContacto != null ? medioContacto : new ArrayList<>();
        this.fechaInicioMisionActual = AppClock.now().toLocalDate();
        this.nombreUsuario = nombreUsuario;
        this.idUsuarioAuth = idUsuarioAuth;
    }
    public Integer getCantidadDonaciones(){
        return donaciones.size();
    }

    public Integer getCantidadDonacionesEfectivizadas() {
        return (int) this.donaciones.stream()
            .filter(donacion -> Boolean.TRUE.equals(donacion.getFueRecibida()))
            .map(this::claveDonacion)
            .distinct()
            .count();
    }

    public String claveDonacion(Donacion donacion) {
        if (donacion.getIdDonacionDonacionesService() != null) {
            return "ds-" + donacion.getIdDonacionDonacionesService();
        }
        if (donacion.getId() != null) {
            return "local-" + donacion.getId();
        }
        return "obj-" + System.identityHashCode(donacion);
    }
    public void registrarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }

    public void completarMisionSiCompletadaYGenerarNotificaciones() {
        if (this.misionActual != null) {
            this.progresoMisionActual = this.misionActual.calcularProgreso(this);
            log.debug("[Flujo 8] Progreso evaluado para donanteId={} ('{}'): misión='{}', progreso={}%, categoría='{}'.",
                    this.id, this.nombreUsuario, this.misionActual.getNombre(),
                    this.progresoMisionActual != null ? this.progresoMisionActual.getProgreso() : null,
                    this.categoria != null ? this.categoria.getNombre() : "sin_categoria");
            if (this.progresoMisionActual.getProgreso() >= 100.0) {
                log.info("[Flujo 8] Misión cumplida al 100% para donanteId={} ('{}'): misión='{}'. Otorgando insignia y evaluando ascenso de categoría.",
                        this.id, this.nombreUsuario, this.misionActual.getNombre());
                this.misionActual.completar(this);
            }
        }
    }
    public List<Insignia> getInsignias(){
        return this.misionesCompletadas.stream().map(MisionCompletada::getInsigniaOtorgada).toList();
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
        log.info("[Flujo 8] Insignia otorgada a donanteId={} ('{}'): '{}'.",
                this.id, this.nombreUsuario, insignia != null ? insignia.getDescripcion() : "sin_descripcion");
    }


    public void agregarMisionCompletada(Mision mision) {
        MisionCompletada completada = new MisionCompletada(
            mision.getInsignia(),
            mision
        );
        this.misionesCompletadas.add(completada);
        log.info("[Flujo 8] Misión '{}' registrada como completada para donanteId={} ('{}', totalCompletadas={}, observerActivo={}).",
                mision.getNombre(), this.id, this.nombreUsuario, this.misionesCompletadas.size(), this.observer != null);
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
        this.fechaInicioMisionActual = AppClock.now().toLocalDate();

        if (nuevaMision != null) {
            this.progresoMisionActual = nuevaMision.calcularProgreso(this);
        } else {
            this.progresoMisionActual = null;
        }

        // La categoría de referencia es la del donante. Si un dato legado no la
        // tiene, se usa la categoría de la misión que se acaba de completar.
        CategoriaDonante categoriaActual = this.categoria != null
            ? this.categoria
            : (misionAnterior != null ? misionAnterior.getCategoria() : null);

        if (nuevaMision == null) {
            if (categoriaActual != null) {
                log.info("[Flujo 8] Categoría final completada para donanteId={} ('{}'): '{}'.",
                        this.id, this.nombreUsuario, categoriaActual.getNombre());
                this.agregarCategoriaCompletada(
                    new CategoriaCompletada(categoriaActual),
                    categoriaActual);
            }
            return;
        }

        CategoriaDonante categoriaNueva = nuevaMision.getCategoria();
        if (categoriaNueva != null && !mismaCategoria(categoriaNueva, categoriaActual)) {
            CategoriaCompletada completada = categoriaActual != null
                ? new CategoriaCompletada(categoriaActual)
                : null;
            this.categoria = categoriaNueva;
            if (completada != null) {
                log.info("[Flujo 8] Ascenso de categoría para donanteId={} ('{}'): '{}' -> '{}'.",
                        this.id, this.nombreUsuario, categoriaActual.getNombre(), categoriaNueva.getNombre());
                this.agregarCategoriaCompletada(completada, categoriaNueva);
            }
        }
        log.debug("[Flujo 8] Nueva misión asignada a donanteId={} ('{}'): '{}', categoría='{}'.",
                this.id, this.nombreUsuario, nuevaMision.getNombre(),
                this.categoria != null ? this.categoria.getNombre() : "sin_categoria");
    }

    private boolean mismaCategoria(CategoriaDonante a, CategoriaDonante b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        Long idA = a.getId();
        Long idB = b.getId();
        if (idA != null && idA != 0 && idB != null && idB != 0) {
            return Objects.equals(idA, idB);
        }
        if (a.getNombre() != null && b.getNombre() != null) {
            return Objects.equals(a.getNombre(), b.getNombre());
        }
        return false;
    }
    private void agregarCategoriaCompletada(CategoriaCompletada categoriaCompletada, CategoriaDonante categoriaNueva){
        this.categoriasCompletadas.add(categoriaCompletada);
        log.info("[Flujo 8] Evento de categoría completada disparado para donanteId={} ('{}'): nuevaCategoría='{}', observerActivo={}.",
                this.id, this.nombreUsuario,
                categoriaNueva != null ? categoriaNueva.getNombre() : "sin_categoria",
                this.observer != null);
        if(this.observer !=null){
            observer.notificarCategoriaCompletada(new CategoriaCompletadaEvento(this, categoriaCompletada, categoriaNueva));
        }
    }
    public void reiniciarMision(){
        this.setFechaInicioMisionActual(AppClock.now().toLocalDate());
        this.recalcularProgreso();
    }
    public Boolean donoEnMes(YearMonth mes){
        return this.getDonaciones().stream().anyMatch( donacion -> YearMonth.from(donacion.getFechaDeCreacion()).equals(mes));
    }
    public Long getMisionesCompletadasEnPeriodo(YearMonth periodo){
        return this.getMisionesCompletadas().stream().filter(m -> YearMonth.from(m.getFechaDeComplecion()).equals(periodo)).count();
    }
}
