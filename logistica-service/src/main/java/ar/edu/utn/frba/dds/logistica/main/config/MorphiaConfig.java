package ar.edu.utn.frba.dds.logistica.main.config;

import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;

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

  @Bean
  public Datastore datastore() {
    String connectionString = String.format("mongodb://%s:%s@%s:%s", username, password, host, port);
    MongoClient mongoClient = MongoClients.create(connectionString);
    Datastore datastore = Morphia.createDatastore(mongoClient, database);
    datastore.getMapper().mapPackage("ar.edu.utn.frba.dds.logistica.main.modelsEntities"); // le dice a Morphia dónde
                                                                                           // buscar las clases @Entity
    datastore.ensureIndexes();
    return datastore;
  }
}