package ar.edu.utn.frba.dds.donaciones.main.infrastructure;

import java.util.List;
import java.util.Map;

public interface AuthClient {
    Long registrarUsuario(String username, String password, String nombreCompleto, String rol);
    Map<String, Long> registrarUsuariosBatch(List<Map<String, String>> usuarios);
}
