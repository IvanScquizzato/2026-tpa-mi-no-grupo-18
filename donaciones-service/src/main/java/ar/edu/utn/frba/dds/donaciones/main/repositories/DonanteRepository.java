package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteRepository extends JpaRepository<Donante, Long> {
  Optional<Donante> findByIdUsuarioAuth(Long idUsuarioAuth);

  @Query("SELECT d FROM Donante d WHERE d.estaActivo = true")
  List<Donante> findAllActivos();

  @Query("SELECT d FROM Donante d WHERE d.id = :id AND d.estaActivo = true")
  Optional<Donante> findByIdActivo(@Param("id") Long id);

  @Query("SELECT d FROM Donante d WHERE d.idUsuarioAuth = :idUsuarioAuth AND d.estaActivo = true")
  Optional<Donante> findByIdUsuarioAuthActivo(@Param("idUsuarioAuth") Long idUsuarioAuth);

  @Query(
      value = """
          SELECT * FROM donantes d
          WHERE (:activo IS NULL OR d.esta_activo = :activo)
            AND (:tipo IS NULL OR d.tipo_persona = :tipo)
            AND (:buscar IS NULL
                 OR LOWER(CONCAT(COALESCE(d.nombre, ''), ' ', COALESCE(d.apellido, ''))) LIKE LOWER(CONCAT('%', :buscar, '%'))
                 OR LOWER(COALESCE(d.razon_social, '')) LIKE LOWER(CONCAT('%', :buscar, '%')))
          """,
      countQuery = """
          SELECT count(*) FROM donantes d
          WHERE (:activo IS NULL OR d.esta_activo = :activo)
            AND (:tipo IS NULL OR d.tipo_persona = :tipo)
            AND (:buscar IS NULL
                 OR LOWER(CONCAT(COALESCE(d.nombre, ''), ' ', COALESCE(d.apellido, ''))) LIKE LOWER(CONCAT('%', :buscar, '%'))
                 OR LOWER(COALESCE(d.razon_social, '')) LIKE LOWER(CONCAT('%', :buscar, '%')))
          """,
      nativeQuery = true
  )
  Page<Donante> buscarPaginados(
      @Param("buscar") String buscar,
      @Param("tipo") String tipo,
      @Param("activo") Boolean activo,
      Pageable pageable
  );
}

