package ar.edu.utn.frba.dds.donaciones.main.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.FormularioDeDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Periodo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;

/**
 * Test de {@link DonacionSpecs} contra H2 + Hibernate reales (bootstrap manual,
 * igual que DonacionRepositoryConteoTest: Boot 4 no trae @DataJpaTest).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DonacionSpecsTest {

  private EntityManagerFactory emf;
  private EntityManager em;
  private DonacionRepository repository;

  private Long idCategoriaAlimentos;
  private Long idSubArroz;
  private Long idSubLeche;
  private Long idSubRemeras;
  private Long idDonacionEntregada;
  private Long idDonacionReingresada;
  private Long idDonacionLeche;
  private Long idDonacionOtroDonante;

  @BeforeAll
  void bootstrap() {
    Configuration cfg = new Configuration();
    cfg.addAnnotatedClass(EntidadBeneficiaria.class);
    cfg.addAnnotatedClass(MedioDeContacto.class);
    cfg.addAnnotatedClass(Categoria.class);
    cfg.addAnnotatedClass(Subcategoria.class);
    cfg.addAnnotatedClass(Donacion.class);
    cfg.addAnnotatedClass(FormularioDeDonacion.class);
    cfg.addAnnotatedClass(Bien.class);
    cfg.addAnnotatedClass(Donante.class);
    cfg.addAnnotatedClass(Representante.class);
    cfg.addAnnotatedClass(EstadoDeUnaDonacion.class);
    cfg.addAnnotatedClass(Periodo.class);
    cfg.addAnnotatedClass(Necesidad.class);
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_DRIVER, "org.h2.Driver");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_URL,
        "jdbc:h2:mem:specs;DB_CLOSE_DELAY=-1;MODE=MySQL");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_USER, "sa");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, "");
    cfg.setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, "create-drop");
    emf = cfg.buildSessionFactory();
    em = emf.createEntityManager();
    repository = new JpaRepositoryFactory(em).getRepository(DonacionRepository.class);
    cargarDatos();
  }

  @AfterAll
  void shutdown() {
    if (em != null && em.isOpen()) {
      em.close();
    }
    if (emf != null && emf.isOpen()) {
      emf.close();
    }
  }

  private void enTransaccion(Consumer<EntityManager> trabajo) {
    EntityTransaction tx = em.getTransaction();
    tx.begin();
    try {
      trabajo.accept(em);
      tx.commit();
    } catch (RuntimeException e) {
      if (tx.isActive()) {
        tx.rollback();
      }
      throw e;
    }
    em.clear();
  }

  private Subcategoria subcategoria(EntityManager em, Categoria cat, String nombre) {
    Subcategoria s = new Subcategoria();
    s.setNombre(nombre);
    s.setCategoria(cat);
    em.persist(s);
    return s;
  }

  private Donacion donacion(EntityManager em, Long idDonante, LocalDate fecha, Subcategoria sub,
      TipoDeEstado... estados) {
    Donacion d = new Donacion();
    d.setIdDonante(idDonante);
    d.setFechaDeCreacion(fecha);
    d.setSubcategoria(sub);
    for (TipoDeEstado tipo : estados) {
      d.agregarEstado(new EstadoDeUnaDonacion(tipo, fecha, null, null));
    }
    em.persist(d);
    return d;
  }

  private void cargarDatos() {
    enTransaccion(em -> {
      Categoria alimentos = new Categoria();
      alimentos.setNombre("Alimentos");
      em.persist(alimentos);
      Categoria ropa = new Categoria();
      ropa.setNombre("Ropa");
      em.persist(ropa);

      Subcategoria arroz = subcategoria(em, alimentos, "ARROZ");
      Subcategoria leche = subcategoria(em, alimentos, "LECHE");
      Subcategoria remeras = subcategoria(em, ropa, "REMERAS");

      // Donante 1: entregada (paso por DEPOSITO y termino ENTREGADA)
      Donacion entregada = donacion(em, 1L, LocalDate.of(2026, 3, 10), arroz,
          TipoDeEstado.DEPOSITO, TipoDeEstado.ENTREGADA);
      // Donante 1: paso por ENTREGADA pero reingreso a DEPOSITO (estado actual DEPOSITO)
      Donacion reingresada = donacion(em, 1L, LocalDate.of(2026, 5, 20), remeras,
          TipoDeEstado.DEPOSITO, TipoDeEstado.ENTREGADA, TipoDeEstado.DEPOSITO);
      Donacion lecheD = donacion(em, 1L, LocalDate.of(2026, 7, 1), leche,
          TipoDeEstado.DEPOSITO);
      // Donante 2: entregada
      Donacion otro = donacion(em, 2L, LocalDate.of(2026, 3, 15), arroz,
          TipoDeEstado.DEPOSITO, TipoDeEstado.ENTREGADA);

      idCategoriaAlimentos = alimentos.getId();
      idSubArroz = arroz.getId();
      idSubLeche = leche.getId();
      idSubRemeras = remeras.getId();
      idDonacionEntregada = entregada.getId();
      idDonacionReingresada = reingresada.getId();
      idDonacionLeche = lecheD.getId();
      idDonacionOtroDonante = otro.getId();
    });
  }

  private Set<Long> ids(Specification<Donacion> spec) {
    EntityTransaction tx = em.getTransaction();
    tx.begin();
    try {
      List<Donacion> resultado = repository.findAll(spec);
      Set<Long> ids = resultado.stream().map(Donacion::getId).collect(Collectors.toSet());
      assertEquals(resultado.size(), ids.size(), "no debe haber duplicados");
      return ids;
    } finally {
      tx.rollback();
      em.clear();
    }
  }

  @Test
  @DisplayName("Sin filtros devuelve todas las donaciones")
  void sinFiltros() {
    Specification<Donacion> spec = DonacionSpecs.porDonante(null)
        .and(DonacionSpecs.porEstadoActual(null))
        .and(DonacionSpecs.porCategorias(List.of()))
        .and(DonacionSpecs.porSubcategorias(null))
        .and(DonacionSpecs.porNecesidad(null))
        .and(DonacionSpecs.porRangoDeFecha(null, null));
    assertEquals(4, ids(spec).size());
  }

  @Test
  @DisplayName("Filtra por donante")
  void porDonante() {
    assertEquals(Set.of(idDonacionEntregada, idDonacionReingresada, idDonacionLeche),
        ids(DonacionSpecs.porDonante(1L)));
  }

  @Test
  @DisplayName("El estado es el ultimo registrado: una reingresada no cuenta como ENTREGADA")
  void porEstadoActualUsaElUltimoEstado() {
    assertEquals(Set.of(idDonacionEntregada, idDonacionOtroDonante),
        ids(DonacionSpecs.porEstadoActual(TipoDeEstado.ENTREGADA)));
    assertEquals(Set.of(idDonacionReingresada, idDonacionLeche),
        ids(DonacionSpecs.porEstadoActual(TipoDeEstado.DEPOSITO)));
    assertEquals(Set.of(), ids(DonacionSpecs.porEstadoActual(TipoDeEstado.VENCIDO)));
  }

  @Test
  @DisplayName("Filtra por categoria y por subcategorias")
  void porCategoriaYSubcategoria() {
    assertEquals(Set.of(idDonacionEntregada, idDonacionLeche, idDonacionOtroDonante),
        ids(DonacionSpecs.porCategorias(List.of(idCategoriaAlimentos))));
    assertEquals(Set.of(idDonacionLeche, idDonacionReingresada),
        ids(DonacionSpecs.porSubcategorias(List.of(idSubLeche, idSubRemeras))));
    assertEquals(Set.of(idDonacionEntregada, idDonacionOtroDonante),
        ids(DonacionSpecs.porSubcategorias(List.of(idSubArroz))));
  }

  @Test
  @DisplayName("Filtra por rango de fecha de creacion (extremos inclusivos)")
  void porRangoDeFecha() {
    assertEquals(Set.of(idDonacionEntregada, idDonacionOtroDonante),
        ids(DonacionSpecs.porRangoDeFecha(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31))));
    assertEquals(Set.of(idDonacionLeche),
        ids(DonacionSpecs.porRangoDeFecha(LocalDate.of(2026, 7, 1), null)));
    assertEquals(Set.of(idDonacionEntregada),
        ids(DonacionSpecs.porRangoDeFecha(null, LocalDate.of(2026, 3, 10))));
  }

  @Test
  @DisplayName("Combina filtros: donante 1 + ENTREGADA + categoria Alimentos")
  void filtrosCombinados() {
    Specification<Donacion> spec = DonacionSpecs.porDonante(1L)
        .and(DonacionSpecs.porEstadoActual(TipoDeEstado.ENTREGADA))
        .and(DonacionSpecs.porCategorias(List.of(idCategoriaAlimentos)));
    assertEquals(Set.of(idDonacionEntregada), ids(spec));
  }
}
