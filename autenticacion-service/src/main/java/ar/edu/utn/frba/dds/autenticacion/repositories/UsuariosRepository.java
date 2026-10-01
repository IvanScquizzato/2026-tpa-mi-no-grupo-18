package ar.edu.utn.frba.dds.autenticacion.repositories;

import ar.edu.utn.frba.dds.autenticacion.modelEntities.Permisos;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Rol;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.TipoRol;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Usuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuariosRepository {
  private final List<Usuario> usuarios;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public UsuariosRepository() {
    this.usuarios = new ArrayList<>();
    precargarUsuariosDePrueba();
  }

  private void precargarUsuariosDePrueba() {
    // 1. Usuario Administrador (user: "admin", pass: "admin123")
    Rol rolAdmin = new Rol(1L, TipoRol.ADMINISTRADOR, List.of(
        new Permisos(1L, "REGISTRAR_DONANTE"),
        new Permisos(2L, "REGISTRAR_DONACION"),
        new Permisos(3L, "VER_RANKING"),
        new Permisos(4L, "GESTIONAR_CAMIONES")
    ));
    usuarios.add(new Usuario(1L, rolAdmin, "Administrador General", "admin", passwordEncoder.encode("admin123")));

    // 2. Usuario Donante (user: "donante_juan", pass: "1234")
    Rol rolDonante = new Rol(2L, TipoRol.DONANTE, List.of(
        new Permisos(5L, "VER_MIS_DONACIONES"),
        new Permisos(6L, "REGISTRAR_DONACION"),
        new Permisos(7L, "VER_INCENTIVOS")
    ));
    usuarios.add(new Usuario(2L, rolDonante, "Juan Perez", "donante_juan", passwordEncoder.encode("1234")));

    // 3. Usuario Entidad Beneficiaria (user: "comedor_sol", pass: "1234")
    Rol rolBeneficiaria = new Rol(3L, TipoRol.ENTIDAD_BENEFICIARIA, List.of(
        new Permisos(8L, "VER_MIS_NECESIDADES"),
        new Permisos(9L, "CREAR_NECESIDAD"),
        new Permisos(10L, "VER_DONACIONES_ASIGNADAS")
    ));
    usuarios.add(new Usuario(3L, rolBeneficiaria, "Comedor El Sol", "comedor_sol", passwordEncoder.encode("1234")));
  }

  public Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario) {
    return this.usuarios.stream()
        .filter(usuario -> usuario.getNombreDeUsuario().equals(nombreDeUsuario))
        .findFirst();
  }

  public void guardar(Usuario usuario) {
    if (usuario.getId() == null) {
      usuario.setId((long) (this.usuarios.size() + 1));
    }
    this.usuarios.add(usuario);
  }
}
