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
public class MisionDonacionesExitosas extends Mision implements EstadoMision {
    private Double donacionesRecibidas;

    public MisionDonacionesExitosas(Insignia insignia, Double donacionesRecibidas) {
        super(insignia);
        this.setNombre("MisionDonacionesExitosas");
        this.setMision(this);
        this.donacionesRecibidas = donacionesRecibidas;
    }

    @Override
    public ProgresoMision calcularProgreso(Donante donante) {
        LocalDate fechaInicio = donante.getFechaDelInicioMisionActual();
        List<Donacion> donacionesFiltradas = donante.getDonaciones().stream()
                .filter(d -> !d.getFechaDeCreacion().isBefore(fechaInicio))
                .toList();

        double recibidas = donacionesFiltradas.stream()
                .filter(d -> Boolean.TRUE.equals(d.getFueRecibida()))
                .count();

        double progreso = recibidas * 100.0 / donacionesRecibidas;
        return new ProgresoMision(progreso, recibidas, donacionesRecibidas);
    }

    private void otorgarRecompensa(Donante donante) {
        donante.otorgarInsignia(this.getInsignia());
    }
}
