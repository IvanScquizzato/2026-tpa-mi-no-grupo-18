package ar.edu.utn.frba.dds.logistica.main.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class MorphiaConfigTest {
  private MorphiaConfig config;

  @BeforeEach
  void setUp() {
    config = new MorphiaConfig();
    ReflectionTestUtils.setField(config, "host", "mongo");
    ReflectionTestUtils.setField(config, "port", 27017);
    ReflectionTestUtils.setField(config, "database", "logistica");
    ReflectionTestUtils.setField(config, "username", "donatrack");
    ReflectionTestUtils.setField(config, "password", "donatrack");
    ReflectionTestUtils.setField(config, "replicaSet", "rs0");
  }

  @Test
  @DisplayName("La URI incluye autenticación y replica set")
  void testUriConCredencialesYReplicaSet() {
    assertEquals(
        "mongodb://donatrack:donatrack@mongo:27017/logistica?authSource=admin&replicaSet=rs0",
        config.connectionString());
  }

  @Test
  @DisplayName("La URI sin credenciales conserva el replica set")
  void testUriSinCredenciales() {
    ReflectionTestUtils.setField(config, "username", "");
    ReflectionTestUtils.setField(config, "password", "");

    assertEquals(
        "mongodb://mongo:27017/logistica?replicaSet=rs0",
        config.connectionString());
  }

  @Test
  @DisplayName("La URI sin replica set no agrega el parámetro")
  void testUriSinReplicaSet() {
    ReflectionTestUtils.setField(config, "replicaSet", "");

    assertEquals(
        "mongodb://donatrack:donatrack@mongo:27017/logistica?authSource=admin",
        config.connectionString());
  }
}
