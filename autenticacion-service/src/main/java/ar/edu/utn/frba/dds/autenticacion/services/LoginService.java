package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.dds.autenticacion.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.dds.autenticacion.dto.UsuarioResponseDTO;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Permisos;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Rol;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.TipoRol;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuariosRepository;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.common.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginService {
  private final UsuariosRepository usuariosRepository;
  private final BCryptPasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  public LoginService(UsuariosRepository usuariosRepository, JwtUtil jwtUtil) {
    this.usuariosRepository = usuariosRepository;
    this.jwtUtil = jwtUtil;
    this.passwordEncoder = new BCryptPasswordEncoder();
  }

  public Usuario autenticarUsuario(String username, String password) {
    Usuario usuario = usuariosRepository.findByNombreDeUsuario(username)
        .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

    // Verificar la contraseña usando BCrypt
    if (!passwordEncoder.matches(password, usuario.getContrasenia())) {
      throw new ResourceNotFoundException("Credenciales inválidas para: " + username);
    }

    return usuario;
  }

  public String generarAccessToken(Usuario usuario) {
    List<String> permisos = (usuario.getRol() != null && usuario.getRol().getPermisos() != null)
        ? usuario.getRol().getPermisos().stream().map(Permisos::getPermiso).toList()
        : List.of();

    String rol = usuario.getRol() != null && usuario.getRol().getTipoRol() != null
        ? usuario.getRol().getTipoRol().name()
        : "";

    return jwtUtil.generarAccessToken(usuario.getNombreDeUsuario(), rol, permisos);
  }

  public String generarRefreshToken(String username) {
    return jwtUtil.generarRefreshToken(username);
  }

  /**
   * Regenera el access token a partir del username validado en un refresh token,
   * releyendo el usuario para que el rol y los permisos viajen siempre actualizados.
   */
  public String generarAccessTokenPorUsername(String username) {
    Usuario usuario = usuariosRepository.findByNombreDeUsuario(username)
        .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

    return generarAccessToken(usuario);
  }

  public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username) {
    Usuario usuario = usuariosRepository.findByNombreDeUsuario(username)
        .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

    return UserRolesPermissionsDTO.builder()
        .username(usuario.getNombreDeUsuario())
        .rol(usuario.getRol().getTipoRol())
        .permisos(usuario.getRol().getPermisos())
        .build();
  }

  public UsuarioResponseDTO registrarUsuario(RegistroUsuarioDTO dto) {
    if (usuariosRepository.findByNombreDeUsuario(dto.username()).isPresent()) {
      throw new IllegalArgumentException("El nombre de usuario '" + dto.username() + "' ya está registrado");
    }

    TipoRol tipoRol = TipoRol.DONANTE;
    if (dto.rol() != null && !dto.rol().isBlank()) {
      try {
        tipoRol = TipoRol.valueOf(dto.rol().toUpperCase());
      } catch (IllegalArgumentException ignored) {
        // default a DONANTE
      }
    }

    List<Permisos> permisos = switch (tipoRol) {
      case ADMINISTRADOR -> List.of(
          new Permisos(1L, "REGISTRAR_DONANTE"),
          new Permisos(2L, "REGISTRAR_DONACION"),
          new Permisos(3L, "VER_RANKING"),
          new Permisos(4L, "GESTIONAR_CAMIONES")
      );
      case DONANTE -> List.of(
          new Permisos(5L, "VER_MIS_DONACIONES"),
          new Permisos(6L, "REGISTRAR_DONACION"),
          new Permisos(7L, "VER_INCENTIVOS")
      );
      case ENTIDAD_BENEFICIARIA -> List.of(
          new Permisos(8L, "VER_MIS_NECESIDADES"),
          new Permisos(9L, "CREAR_NECESIDAD"),
          new Permisos(10L, "VER_DONACIONES_ASIGNADAS")
      );
      default -> List.of();
    };

    Rol rol = new Rol(null, tipoRol, permisos);
    String nombre = (dto.nombre() != null && !dto.nombre().isBlank()) ? dto.nombre() : dto.username();
    Usuario nuevoUsuario = new Usuario(null, rol, nombre, dto.username(), passwordEncoder.encode(dto.password()));

    usuariosRepository.guardar(nuevoUsuario);

    return new UsuarioResponseDTO(nuevoUsuario.getId(), nuevoUsuario.getNombreDeUsuario(), tipoRol.name());
  }
}
