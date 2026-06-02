# Convenciones de Notificaciones (Twilio & Persistencia)

En este proyecto utilizamos un sistema de notificaciones flexible que soporta tanto la **Twilio Content API** (Templates) como mensajes de texto enriquecidos generados localmente para asegurar la entrega en entornos de prueba (Twilio Trial).

## Formatos de Mensajes Actuales (Emoji-Free para SMS)

Para garantizar la entrega en SMS (evitando el error 30044 de Twilio Trial), utilizamos formatos enriquecidos pero sin emojis.

### 1. Asignación de Donación (Para el Donante)
```text
¡GRACIAS POR TU DONACION!
--------------------------------
Hola {{1}}, ¡tu generosidad es increible!

Confirmamos que tu donacion ha sido asignada:
Detalle: {{2}}
Entidad: {{3}}

Gracias a vos, hoy estamos un paso mas cerca de ayudar a quienes mas lo necesitan.
```

### 2. Nueva Donación Asignada (Para la Entidad)
```text
NUEVA DONACION ASIGNADA
Hola {{1}}, se te asigno:
Detalle: {{2}}
Por favor coordina recepcion. ¡Gracias!
```

## Persistencia y Estados
Todas las notificaciones se registran en el `NotificacionRepository` a través del `NotificacionServiceImpl`.
- **Flujo:** Guardado inicial (creación) -> Intento de envío -> Guardado final (actualización de estado).
- **Estados posibles:** `ENVIADA`, `ERROR`.

## Uso de Templates (Content API)
El sistema está preparado para usar SIDs de Twilio. Si se configura un `contentSid` en la `PlantillaCanal`, el adaptador de WhatsApp lo priorizará automáticamente.

| Variable | Contenido |
| :--- | :--- |
| `{{1}}` | Nombre del Destinatario (Donante/Entidad) |
| `{{2}}` | Detalle de la Donación |
| `{{3}}` | Nombre de la Entidad (Solo para Donante) |

---
**Nota de Arquitectura:** Se recomienda mantener el `contentSid` fuera del dominio en futuras refactorizaciones, delegando el mapeo de SIDs a la capa de infraestructura.
