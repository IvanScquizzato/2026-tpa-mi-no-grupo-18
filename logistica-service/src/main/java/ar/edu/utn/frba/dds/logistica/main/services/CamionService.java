package ar.edu.utn.frba.dds.logistica.main.services;

import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import java.util.List;

public interface CamionService {
    List<CamionResponse> listarTodos();
    CamionResponse buscarPorId(String id);
    CamionResponse agregarCamion(CamionRequest request);
    CamionResponse modificarChofer(String id, String nuevoChofer);
    CamionResponse modificarEstado(String id, Boolean estaEnDeposito);
    CamionResponse iniciarViaje(String id);
    void eliminarCamion(String id);
}
