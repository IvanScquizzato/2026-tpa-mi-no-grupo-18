package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.DonanteDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccesoServiceImpl {

    private final AccesoApiService accesoApiService;

    public AccesoServiceImpl(AccesoApiService accesoApiService) {
        this.accesoApiService = accesoApiService;
    }

    public List<DonanteDto> getAll() {
        return accesoApiService.getAll();
    }
}
