package ar.edu.utn.frba.dds.logistica.main.services;

import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionAsignadaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeDonacionRequest;
import java.util.List;

public interface RecepcionDonacionService {
    void procesarAsignacion(DonacionAsignadaRequest request);
    public DonacionResponse cargarPesaje(PesajeDonacionRequest request, Long id);
    public PesajeResponse getPesaje(Long idDonacion);
    public List<PesajeResponse> getPesajes(List<Long> idDonaciones);

}
