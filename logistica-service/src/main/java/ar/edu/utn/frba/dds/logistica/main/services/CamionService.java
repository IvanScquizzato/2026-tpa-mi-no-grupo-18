package ar.edu.utn.frba.dds.logistica.main.services;

import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import java.util.List;

public interface CamionService {
    List<CamionResponse> listarTodos();
    CamionResponse buscarPorId(Long id);
    CamionResponse agregarCamion(CamionRequest request);
    CamionResponse modificarChofer(Long id, String nuevoChofer);
    CamionResponse modificarEstado(Long id, Boolean estaEnDeposito);
    void eliminarCamion(Long id);
}
