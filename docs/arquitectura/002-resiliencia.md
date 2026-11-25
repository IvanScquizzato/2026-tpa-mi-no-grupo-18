# 002 — Resiliencia para incentivos, logistica, notificaciones

- **Fecha:** 2026-11-23
- **Actualizado:** 2026-11-24
- **Estado:** aceptada
- **Reemplaza a:** —

## Contexto

En la integración entre los servicios e incentivos no existe un patrón para la recuperación de información. Tampoco funciona el retry ni el backoff exponencial, porque están armados para errores 5xx; en caso de estar caído el servicio, rompe todo al primer intento.

Hay una diferencia de persistencia que condiciona la solución:

- `donaciones-service` usa MySQL 8 + JPA, con transacciones locales.
- `logistica-service` usa MongoDB 7 + Morphia, no JPA/MySQL.
- El MongoDB de `docker-compose.yml` es standalone; en ese modo no hay transacciones multi-documento. Para usar `datastore.withTransaction` hace falta un replica set, aunque sea de un nodo.

## Opciones

- **Patrón outbox**: se guarda en la misma transacción el evento de comunicación a incentivos y logística service.
- **Cola de mensajes**: se adaptan todas las conexiones para manejarse con cola de mensajes.
- **Resync por pull**: los diferentes servicios se sincronizan por pull.

## Decisión

- **Patrón outbox**: se opta por este patrón para no perder los datos enviados cuando el servicio B está caído. Todos los datos que deben ser enviados se persisten en la misma transacción que el cambio de negocio.
- **Donaciones**: outbox JPA en la tabla `evento_pendiente`, dentro de la misma transacción `@Transactional` que la donación.
- **Logística**: outbox Morphia en la colección `evento_pendiente`, dentro de una transacción Mongo (`datastore.withTransaction`) junto con el documento de negocio que origina el evento (`Entrega` o `Donacion`). Esto exige:
  - MongoDB como replica set de un nodo en `docker-compose.yml`;
  - repositorios session-aware que reciban la `MorphiaSession`;
  - llamadas HTTP y publicaciones Rabbit **después** del commit, nunca dentro de la transacción.

### Slices de implementación

El change original se dividió en cinco changes de OpenSpec, en este orden:

| Slice | Change                         | Alcance                                          |
| ----- | ------------------------------ | ------------------------------------------------ |
| S1    | `outbox-donaciones-incentivos` | Outbox JPA en donaciones + destino incentivos    |
| S2    | `outbox-donaciones-logistica`  | Destino logística + upsert idempotente           |
| S3a   | `outbox-logistica-mongo`       | Replica set, colección y dispatcher en logística |
| S3b   | `outbox-logistica-donaciones`  | Camino inverso + no regresión en donaciones      |
| S4    | `outbox-observabilidad`        | Consulta, replay, retención y evidencia E2E      |

## Consecuencias

- (+) Resiliencia: si el destino está caído, el evento queda `PENDIENTE` y se reintenta.
- (+) Atomicidad: en donaciones, el rollback JPA no deja evento; en logística, la transacción Mongo revierte negocio y evento.
- (+) Simplicidad frente a Rabbit: no se reescriben todas las integraciones ni se hace crítico el broker.
- (-) Cohesión: no se llega a un desacople temporal total, sino parcial. Los mensajes no se quedan esperando a que el servicio esté levantado; un cron se encarga.

## Descartado

- **Cola de mensajes**: se descartó porque implica retocar todas las conexiones y no hay suficiente tiempo para testear todas las integraciones. Hubiera favorecido la cohesión, acoplamiento y performance porque absorbe los picos de carga instanciando más consumidores, pero no es la solución más rápida ni sencilla.

- **Resync por pull**: no se eligió porque no resuelve la recuperación inmediata ni la trazabilidad de cada evento.

---

## Consideraciones

- Notificaciones ya usa una cola de mensajes; no se toca ni se agrega ningún patrón outbox.
- No consideramos la caída de Rabbit: es infraestructura, no un servicio complementario.
- No consideramos la resiliencia para servicios core. Por ejemplo: si donaciones se encuentra caído, nunca vas a poder crear una donación. Pero si incentivos está caído, podés crear la donación y, cuando se reincorpore, se debe procesar el incentivo al usuario.
- En el caso de autenticación y el proceso batch, se encara en otra especificación.
- La replicación de alta de donantes (`agregarDonante`) queda fuera del outbox; se mantiene el comportamiento actual.

### Rabbit

- Se centralizó el afterCommit y publishNow (podría haber tenido un outboxPublisher, pero lo descarté).
- Los mensajes que no pueden ser ruteados se loguean.

### Notificaciones

- Para asegurar la idempotencia de notificaciones en Rabbit, se genera un `event_id` en base al origen, tipo, `idDonacion`, destinatario y periodo en los productores. **Se usa una DLQ y una TTL.**
- Cada notificación ahora tiene un `entrega_id` y varias `entrega_notificacion` unique por contacto y `notificacion_id`; el gestor de notificaciones las registra.

### Incentivos

- Donaciones hacia un post a Incentivos con todas las donaciones nuevas, para mantener las bases sincronizadas. Nosotros teníamos que asegurarnos que esa transacción ---Crear todas las donaciones en el servicio de Donaciones y el evento Outbox pendiente--- terminen antes de que el servicio de Incentivos comience a procesar las donaciones, por lo que precisabamos una nueva transacción. No podíamos definir @Transactional(REQUIRES_NEW) debido a que se llama con this y no pasa por el proxy de bindeo, tuvimos que utilizar un TransactionalTemplate, que es más pesado pero permite el uso de @Transactional(REQUIRES_NEW).
