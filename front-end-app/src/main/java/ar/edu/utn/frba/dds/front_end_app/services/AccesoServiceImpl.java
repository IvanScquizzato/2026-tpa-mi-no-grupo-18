package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccesoServiceImpl {

    private final DonanteApiService donanteApiService;

    public AccesoServiceImpl(DonanteApiService donanteApiService) {
        this.donanteApiService = donanteApiService;
    }

    public List<DonanteDto> getAll() {
        return donanteApiService.getAll();
    }
}
