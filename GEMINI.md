# Convenciones de Notificaciones (Twilio Content API)

En este proyecto utilizamos la Content API de Twilio para enviar mensajes de WhatsApp enriquecidos (con botones, imágenes, etc.).

## Templates de WhatsApp

### 1. Asignación de Donación Realizada (Donante)
- **Content SID:** `HXad64e0c4be563543a347b351af17db40`
- **Uso:** Se envía al donante cuando su donación ha sido asignada a una entidad.
- **Variables del Template:**
  - `{{1}}`: Nombre del Donante.
  - `{{2}}`: Detalle/Descripción de la donación.
  - `{{3}}`: Nombre de la Entidad Beneficiaria.

### 2. Nueva Donación Asignada (Entidad)
- **Content SID:** `HXd84f529d3ab4b0dccd866a4a260c27f3`
- **Uso:** Se envía a la entidad beneficiaria cuando se le asigna una donación.
- **Variables del Template:**
  - `{{1}}`: Nombre de la Entidad.
  - `{{2}}`: Detalle/Descripción de la donación.

## Implementación en el Código
Para usar un template, se debe configurar la `PlantillaCanal` en el servicio:

```java
PlantillaCanal plantilla = new PlantillaCanal();
plantilla.setContentSid(env.getProperty("TWILIO_DONACION_ASIGNADA_DONANTE"));
plantilla.getVariables().put("1", nombre);
plantilla.getVariables().put("2", detalle);
// ...
notificacion.setPlantillaCanal(plantilla);
```
