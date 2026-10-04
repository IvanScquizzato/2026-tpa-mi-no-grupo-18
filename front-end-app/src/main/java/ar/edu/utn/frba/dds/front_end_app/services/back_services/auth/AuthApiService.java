package ar.edu.utn.frba.dds.front_end_app.services.back_services.auth;

import ar.edu.utn.frba.dds.front_end_app.dto.RegistroAuthRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.UsuarioResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AuthApiService {

    private static final Logger log = LoggerFactory.getLogger(AuthApiService.class);
    private final String authServiceUrl;
    private final WebClient webClient;

    public AuthApiService(@Value("${auth.service.url:http://localhost:8084/api}") String authServiceUrl) {
        this.authServiceUrl = authServiceUrl;
        this.webClient = WebClient.builder().build();
    }

    public UsuarioResponseDTO registrar(String username, String password, String confirmPassword, String nombreCompleto, String rol) {
        validarCredenciales(username, password, confirmPassword);
        RegistroAuthRequest request = new RegistroAuthRequest(username, password, nombreCompleto, rol);
        return registrarUsuario(request);
    }

    public UsuarioResponseDTO registrarUsuario(RegistroAuthRequest request) {
        String url = authServiceUrl + "/auth/register";
        log.info("Registrando usuario en auth-service: {}", url);

        return webClient
                .post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UsuarioResponseDTO.class)
                .block();
    }

    private void validarCredenciales(String username, String password, String confirmPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Las contraseñas ingresadas no coinciden.");
        }
    }
}
