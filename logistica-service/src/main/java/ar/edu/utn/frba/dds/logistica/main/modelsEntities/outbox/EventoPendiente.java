package ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity("evento_pendiente")
public class EventoPendiente {
  @Id
  private String id;
  private DestinoEvento destino;
  private TipoEventoOutbox tipo;
  private String payload;
  private EstadoEventoPendiente estado;
  private Instant creadoEn;
  private String ultimoError;
}
