package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonacionApiService;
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
}
