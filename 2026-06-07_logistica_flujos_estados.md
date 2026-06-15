# Progreso Logística - Definición de Flujos y Estados - 2026-06-07

Se definió la matriz de estados y la interacción entre el Servicio de Donaciones y el Servicio de Logística, resolviendo dudas sobre la replanificación y el desacoplamiento de entidades.

## 1. Matriz de Estados por Escenario

### Escenario 1: Camino Feliz (Entrega Exitosa)
| Paso | Estado Donación (Core) | Estado Entrega (Logística) | Acción / Requerimiento |
| :--- | :--- | :--- | :--- |
| 1. Registro | `DEPOSITO` | (No existe) | Ingreso físico al depósito. |
| 2. Match | `ASIGNACION_REALIZADA` | (No existe) | Algoritmo vincula Donante-Entidad. |
| 3. Planes | `LISTA_PARA_ENTREGAR` | `PENDIENTE` | El Planificador crea la Entrega y el Viaje. |
| 4. Salida | `EN_TRASLADO` | `PENDIENTE` | Chofer inicia viaje. URL de Seguimiento enviada. |
| 5. Recibo | `ENTREGADA` | `EXITOSA` | Entidad sube FOTOS (Obligatorio). |

### Escenario 2: Falla Temporal (Replanificación)
| Paso | Estado Donación (Core) | Estado Entrega (Logística) | Acción / Requerimiento |
| :--- | :--- | :--- | :--- |
| 1. Fallo | `ENTREGA_FALLIDA` | `NO_RECIBIDA` | Chofer marca "Cerrado" + Observaciones. |
| 2. Retorno | `DEPOSITO` | `NO_RECIBIDA` | Vuelve a base. Mantiene asignación a Entidad. |
| 3. Re-Plan | `LISTA_PARA_ENTREGAR` | `PENDIENTE` (Nueva) | El Planificador crea una NUEVA instancia de Entrega. |

### Escenario 3: Falla Definitiva (Rechazo/Mal Estado)
| Paso | Estado Donación (Core) | Estado Entrega (Logística) | Acción / Requerimiento |
| :--- | :--- | :--- | :--- |
| 1. Rechazo | `ENTREGA_FALLIDA` | `NO_RECIBIDA` | Motivo: "Mal estado". |
| 2. Final | `VENCIDO` o `DEPOSITO` | (Cancelada) | Admin quita asignación. La donación sale del circuito. |

## 2. Decisiones de Diseño y Arquitectura

- **Desacoplamiento de Estados:** El Service de Donaciones es el "dueño" del historial de negocio (`LISTA_PARA_ENTREGAR`, `EN_TRASLADO`), mientras que Logística maneja el estado operativo de la `Entrega` (`PENDIENTE`, `EXITOSA`, `NO_RECIBIDA`).
- **Navegabilidad del Planificador:** Para que el Planificador sepa a dónde llevar una donación sin que esta "conozca" a la entidad, se optó por:
    - **Opción A (Navegabilidad por Entidad):** El Planificador recorre las Entidades Beneficiarias y sus `donacionesRecibidas`.
    - **Opción B (Etiqueta Logística):** Agregar un `entidadDestinoId` opcional en el modelo de `Donacion` de Logística para facilitar el filtrado.
- **Ubicación Física:** Se agregará un atributo `estaEnDeposito` (o `ubicacion`) a la `Donacion` para que el Planificador solo tome lo que está físicamente disponible para cargar.
- **Instancias de Entrega:** Si una donación se replanifica, se crea un nuevo objeto `Entrega`. El objeto anterior queda como registro histórico del fallo.

## 3. Próximos Pasos
- Implementar la clase `Entrega` con soporte para `List<Foto>` y `observaciones`.
- Desarrollar la lógica del `PlanificadorDeRutasDeEntrega` (método `planificarRutas`).
- Configurar el sistema de notificaciones asíncrono para los cambios de estado.
