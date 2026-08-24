package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.generadoresCategoriaCompletada;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.CategoriaCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.IGeneradorPaqueteDonanteCategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteBroker.PaqueteBroker;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteBroker.PropertiesBroker;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class GeneradorPaqueteDonanteCategoriaCompletadaBroker implements IGeneradorPaqueteDonanteCategoriaCompletada {
  @Override
  public Optional<IPaquete> generarPaqueteSiCorresponde(CategoriaCompletadaEvento categoriaCompletadaEvento) {
    //Mock

    String mensajeJson = "{\"usuarioId\": 12345, \"accion\": completo_categoria}";
    byte[] payload = mensajeJson.getBytes(StandardCharsets.UTF_8);

    // 2. Instanciamos el record PropertiesBroker con metadatos del mensaje
    PropertiesBroker propiedades = new PropertiesBroker(
        "application/json",             // contentType
        UUID.randomUUID().toString(),   // correlationId (para trazar el mensaje)
        1,                              // prioridad
        "queue.respuestas.incentivos"   // replyTo (a dónde responder si aplica)
    );

    // 3. Definimos los headers personalizados del mensaje
    Map<String, String> headers = Map.of(
        "sistema-origen", "API-Usuarios",
        "version-evento", "1.0",
        "reintentos", "0"
    );

    // 4. Definimos el routing key (hacia qué cola/exchange va dirigido)
    String routingKey = "incentivos.eventos.usuario_registrado";

    // 5. Finalmente, creamos el PaqueteBroker
    PaqueteBroker paqueteBroker = new PaqueteBroker(
        routingKey,
        payload,
        propiedades,
        headers
    );
    return Optional.of(paqueteBroker);
  }
}
