package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.generadoresMisionCompletada;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.IGeneradorPaqueteDonanteMisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.MisionCompletadaEvento;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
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
public class GeneradorPaqueteDonanteMisionCompletadaBroker implements IGeneradorPaqueteDonanteMisionCompletada {
  @Override
  public Optional<IPaquete> generarPaqueteSiCorresponde(MisionCompletadaEvento misionCompletadaEvento) {
    //Mock

    String mensajeJson = "{\"usuarioId\": 12345, \"accion\": completo_mision}";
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

    // 4. Definimos la routing key (hacia qué cola/exchange va dirigido)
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
