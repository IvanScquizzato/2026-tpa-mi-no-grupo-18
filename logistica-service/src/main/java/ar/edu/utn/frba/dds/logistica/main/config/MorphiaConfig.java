package ar.edu.utn.frba.dds.logistica.main.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MorphiaConfig {

  @Value("${mongo.host}")
  private String host;
  @Value("${mongo.port}")
  private int port;
  @Value("${mongo.username}")
  private String username;
  @Value("${mongo.password}")
  private String password;
  @Value("${mongo.database}")
  private String database;
  @Value("${mongo.replica-set:}")
  private String replicaSet;

  @Bean
  public MongoClient mongoClient() {
    return MongoClients.create(connectionString());
  }

  String connectionString() {
    String options = buildConnectionOptions();
    if (hasCredentials()) {
      return String.format(
          "mongodb://%s:%s@%s:%s/%s%s",
          username, password, host, port, database, options);
    }
    return String.format(
        "mongodb://%s:%s/%s%s",
        host, port, database, options);
  }

  private boolean hasCredentials() {
    return username != null && !username.trim().isEmpty()
        && password != null && !password.trim().isEmpty();
  }

  private String buildConnectionOptions() {
    StringBuilder options = new StringBuilder();
    if (hasCredentials()) {
      options.append("authSource=admin");
    }
    if (replicaSet != null && !replicaSet.isBlank()) {
      if (!options.isEmpty()) {
        options.append("&");
      }
      options.append("replicaSet=").append(replicaSet);
    }
    return options.isEmpty() ? "" : "?" + options;
  }

  @Bean
  public Datastore datastore(MongoClient mongoClient) {
    dev.morphia.config.MorphiaConfig config = dev.morphia.config.MorphiaConfig.load()
        .database(database)
        .packages(List.of("ar.edu.utn.frba.dds.logistica.main.modelsEntities"));

    return Morphia.createDatastore(mongoClient, config);
  }
}