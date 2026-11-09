package ar.edu.utn.frba.dds.logistica.main.config;

import dev.morphia.Datastore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

@Configuration
public class ResetDatabase {

  private final String databaseMode;

  public ResetDatabase(@Value("${DATABASE_MODE}") String databaseMode) {
    this.databaseMode = databaseMode;
  }

  @Bean
  @Profile("dev")
  @Order(1)
  public CommandLineRunner resetearBaseDeDatos(Datastore datastore) {
    if(databaseMode != null && databaseMode.equals("create")) {
      return args -> {
        System.out.println("⚠️ Conectado mediante Morphia. Vaciando base de datos...");

        datastore.getDatabase().drop();
        System.out.println("✅ Base de datos MongoDB limpiada exitosamente (Drop completo)");
      };
    }
    return null;
  }
}