package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonacionApiService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DonacionService {
  private final DonacionApiService donacionApiService;

  public DonacionService(DonacionApiService donacionApiService) {
    this.donacionApiService = donacionApiService;
  }
  public List<DonacionResponse> getDonacionesByNecesidad(Long idNecesidad){
    return donacionApiService.getDonacionesByNecesidad(idNecesidad);
  }
  public void confirmarDonacion(Long id, String motivo, String autor){
    CambiarEstadoRequest request = new CambiarEstadoRequest(motivo, LocalDate.now(),"ENTREGADA", autor);
    donacionApiService.confirmarDonacion(id, request);
  }
}
