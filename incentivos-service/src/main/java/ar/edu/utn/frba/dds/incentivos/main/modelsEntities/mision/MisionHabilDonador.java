package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MisionHabilDonador extends Mision implements EstadoMision {
    private Double cantidadDeBienesEnDonacion;

    public MisionHabilDonador(Insignia insignia, Double cantidadDeBienesEnDonacion) {
        super(insignia);
        this.setNombre("MisionHabilDonador");
        this.setMision(this);
        this.cantidadDeBienesEnDonacion = cantidadDeBienesEnDonacion;
    }

    @Override
    public ProgresoMision calcularProgreso(Donante donante) {
        LocalDate fechaInicio = donante.getFechaDelInicioMisionActual();
        List<Donacion> donacionesFiltradas = donante.getDonaciones().stream()
                .filter(d -> !d.getFechaDeCreacion().isBefore(fechaInicio))
                .toList();

        double maxCantidad = donacionesFiltradas.stream()
                .mapToDouble(Donacion::getCantidadDeBien)
                .max()
                .orElse(0.0);

        double progreso = maxCantidad * 100.0 / cantidadDeBienesEnDonacion;
        return new ProgresoMision(progreso, maxCantidad, cantidadDeBienesEnDonacion);
    }

    private void otorgarRecompensa(Donante donante) {
        donante.otorgarInsignia(this.getInsignia());
    }
}
