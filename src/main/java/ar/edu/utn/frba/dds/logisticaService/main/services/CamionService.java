package ar.edu.utn.frba.dds.logisticaService.main.services;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.camion.CamionResponse;
import java.util.List;

public interface CamionService {
    List<CamionResponse> listarTodos();
    CamionResponse buscarPorId(Long id);
    CamionResponse agregarCamion(CamionRequest request);
    CamionResponse modificarChofer(Long id, String nuevoChofer);
    void eliminarCamion(Long id);
}
