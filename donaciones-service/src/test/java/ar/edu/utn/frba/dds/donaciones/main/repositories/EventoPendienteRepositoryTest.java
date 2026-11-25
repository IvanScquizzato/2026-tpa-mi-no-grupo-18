package ar.edu.utn.frba.dds.donaciones.main.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.TipoEventoOutbox;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EventoPendienteRepositoryTest {

  private EntityManagerFactory emf;
  private EntityManager em;
  private EventoPendienteRepository repository;

  @BeforeAll
  void bootstrap() {
    Configuration cfg = new Configuration();
    cfg.addAnnotatedClass(EventoPendiente.class);
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_DRIVER, "org.h2.Driver");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_URL,
        "jdbc:h2:mem:outboxRepo;DB_CLOSE_DELAY=-1;MODE=MySQL");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_USER, "sa");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, "");
    cfg.setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, "create-drop");
    SessionFactory sf = cfg.buildSessionFactory();
    emf = sf;
    em = emf.createEntityManager();
    repository = new JpaRepositoryFactory(em).getRepository(EventoPendienteRepository.class);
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

  @Test
  @DisplayName("Devuelve solo los PENDIENTE ordenados por creadoEn e id")
  void testFindPendientesOrdenados() {
    LocalDateTime base = LocalDateTime.of(2026, 10, 15, 12, 0);
    enTransaccion(em -> {
      em.persist(evento(EstadoEventoPendiente.PENDIENTE, base.plusMinutes(2)));
      em.persist(evento(EstadoEventoPendiente.ENTREGADO, base));
      em.persist(evento(EstadoEventoPendiente.PENDIENTE, base));
      em.persist(evento(EstadoEventoPendiente.FALLIDO, base.plusMinutes(1)));
    });

    EntityTransaction tx = em.getTransaction();
    tx.begin();
    try {
      List<EventoPendiente> pendientes =
          repository.findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE);
      assertEquals(2, pendientes.size());
      assertEquals(base, pendientes.get(0).getCreadoEn());
      assertEquals(base.plusMinutes(2), pendientes.get(1).getCreadoEn());
      tx.commit();
    } catch (RuntimeException e) {
      if (tx.isActive()) {
        tx.rollback();
      }
      throw e;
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

  private EventoPendiente evento(EstadoEventoPendiente estado, LocalDateTime creadoEn) {
    return new EventoPendiente(
        null,
        DestinoEvento.INCENTIVOS,
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        "{}",
        estado,
        creadoEn,
        null);
  }
}
