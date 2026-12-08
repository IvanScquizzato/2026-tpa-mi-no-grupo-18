package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "evento_pendiente",
    indexes = @Index(name = "idx_evento_pendiente_estado_creado", columnList = "estado, creado_en")
)
public class EventoPendiente {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "destino", nullable = false)
  private DestinoEvento destino;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", nullable = false)
  private TipoEventoOutbox tipo;

  @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false)
  private EstadoEventoPendiente estado;

  @Column(name = "creado_en", nullable = false)
  private LocalDateTime creadoEn;

  @Column(name = "ultimo_error", length = 2000)
  private String ultimoError;
}
