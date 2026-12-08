package ar.edu.utn.frba.dds.autenticacion.repositories;

import ar.edu.utn.frba.dds.autenticacion.modelEntities.Usuario;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario);
  List<Usuario> findAllByNombreDeUsuarioIn(Collection<String> nombresDeUsuario);

  default Usuario guardar(Usuario usuario) {
    return save(usuario);
  }
}
