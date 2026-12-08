# Automatización n8n — Difusión de insignias

Requerimiento del enunciado: *"Cada vez que una persona donante obtenga una insignia, el sistema
activará automáticamente un flujo de procesamiento [...] generará una imagen asociada a la insignia
obtenida [y] publicará el contenido en una red social"*, con una herramienta low-code (n8n).

| Archivo | Workflow | Webhook | Origen en el sistema |
|---|---|---|---|
| `workflows/difusion-insignias.json` | Difusión automática de insignias | `POST /webhook/insignias` | `incentivos-service` → `PaqueteN8NAdapter` |

`workflows/difusion-ranking.json` es el workflow viejo de ranking. **No forma parte del flujo 8** y
no está cableado desde Java: el ranking mensual se persiste y se muestra en la vista de la persona
administradora. No lo uses como evidencia del flujo 8.

## Cómo funciona

El flujo tiene cinco nodos:

```text
Webhook (POST) -> Edit Fields (URL de imagen en Cloudinary) -> Telegram: sendPhoto
             -> Evidencia (estado + URL) -> Respond to Webhook
```

1. **Webhook**: recibe el JSON desde `incentivos-service` y responde con el nodo *Respond*.
2. **Edit Fields**: construye `url_imagen_final`, una URL de transformación de Cloudinary
   (cloud `dswyt6cje`) que superpone el texto sobre una imagen de fondo ya subida a esa cuenta.
   La imagen se genera on-the-fly; no hay un paso de subida.
3. **Telegram – Send a photo message**: publica la imagen con un caption en el chat/canal configurado,
   usando la credencial de Telegram (el bot token no se versiona).
4. **Evidencia**: toma la respuesta de Telegram y arma `{ estado: "ENVIADA", evidenciaUrl: ... }`.
5. **Respond to Webhook**: devuelve esa evidencia al `incentivos-service`.

### Payload de entrada

Lo arma `GeneradorPaqueteDonanteMisionCompletadaN8N`:

```json
{
  "nombreUsuario": "juanperez",
  "nombreInsignia": "Donante Legendario",
  "tipoMision": "Racha",
  "claveIdempotencia": "uuid-de-la-mision-completada"
}
```

- Fondo según el nombre de la insignia: contiene `legendario` -> `bg_oro`; contiene `activo` ->
  `bg_plata`; cualquier otro -> `bg_bronce`.
- Texto en la imagen: "¡Felicitaciones {nombreUsuario}!", "NUEVA INSIGNIA DESBLOQUEADA",
  `{nombreInsignia}`, "Mision {tipoMision}".
- Caption: `¡Felicitaciones a {nombreUsuario} por haber conseguido la insignia de {nombreInsignia}! 🎉`

### Respuesta esperada

```json
{
  "estado": "ENVIADA",
  "evidenciaUrl": "https://t.me/c/1130130903/42"
}
```

`PaqueteN8NAdapter` guarda `estado` y `evidenciaUrl` en el paquete. Si n8n o Telegram fallan, la
publicación queda pendiente o en error y el scheduler la reintenta; la misión, la insignia y la
categoría no se bloquean.

### Ciclo de vida en Java

```text
Misión completada -> DonanteEventoObserver -> PaqueteN8N (PENDIENTE)
EnvioDePaquetesSchedule (cada 60 s)
  -> PaqueteService.enviarPaquetes -> PaqueteN8NAdapter
       -> POST ${N8N_WEBHOOK_URL}
       -> éxito: estado ENVIADA + evidenciaUrl
       -> error transitorio: reintento
       -> error de configuración: ERROR sin endpoint dummy
```

`GET /incentivos/{id}/insignias` expone el estado y la evidencia de cada insignia para que la vista de
Incentivos muestre “Publicado” con el link o “Publicación pendiente/error”.

## Levantar n8n e importar el workflow

Con el perfil opcional del compose:

```bash
docker compose --profile n8n up -d n8n
```

O con un contenedor manual:

```bash
docker run -d --name mi-n8n -p 5678:5678 -v n8n_data:/home/node/.n8n n8nio/n8n

# importar (desde la raíz del repo)
docker cp n8n/workflows mi-n8n:/tmp/workflows
docker exec mi-n8n n8n import:workflow --separate --input=/tmp/workflows
```

Después, en la UI (http://localhost:5678):

1. Crear la credencial **Telegram API** con el token del bot (pedírselo a quien tenga el bot o crear
   uno nuevo con @BotFather) y asignarla al nodo *Send a photo message*. El workflow exportado trae un
   id de credencial de la instancia original; hay que reasignarla.
2. Revisar `chatId` si se publica en otro chat/canal. Para la demo conviene un chat/canal de prueba.
3. Verificar que el nodo Webhook tenga **Respond: Using Respond to Webhook Node**.
4. Guardar y **activar** el workflow. La URL de producción es `/webhook/insignias`; la de prueba es
   `/webhook-test/insignias`.

Las imágenes de fondo (`bg_oro`, `bg_plata`, `bg_bronce`) viven en la cuenta de Cloudinary; si se usa
otra cuenta hay que subirlas con esos *public IDs* y cambiar el cloud name en *Edit Fields*.

## Conectar incentivos-service

```bash
# incentivos-service en Docker usando el perfil n8n
N8N_WEBHOOK_URL=http://n8n:5678/webhook/insignias

# incentivos-service en el host
N8N_WEBHOOK_URL=http://localhost:5678/webhook/insignias
```

Si `N8N_WEBHOOK_URL` no está definida, el adapter marca el paquete como `ERROR` de configuración y no
usa el endpoint dummy. Para la demo, definir la variable en `.env` o en el compose.

El `RestTemplate` compartido de `common-lib` usa HTTP/1.1 con timeouts explícitos: el upgrade a HTTP/2
del cliente JDK contra n8n (Node/Express) queda esperando respuesta y bloquea el scheduler de envíos.

Prueba manual:

```bash
curl -i -X POST http://localhost:5678/webhook/insignias \
  -H 'Content-Type: application/json' \
  -d '{"nombreUsuario":"juanperez","nombreInsignia":"Donante Legendario","tipoMision":"Racha","claveIdempotencia":"demo-1"}'
```

La respuesta debe ser `200` con `{ "estado": "ENVIADA", "evidenciaUrl": "..." }`.

> En un chat privado, `https://t.me/c/<chatId>/<messageId>` puede no ser un link público. Para la
> demo, usar un canal o aceptar el identificador como evidencia.

## Volver a exportar tras cambios en la UI

```bash
docker exec mi-n8n n8n export:workflow --all --pretty --separate --output=/tmp/export/
docker cp mi-n8n:/tmp/export/. n8n/workflows/   # renombrar y quitar "shared"/metadatos antes de commitear
```

No exportar credenciales (`export:credentials`) al repo.

## Estado

- **Insignias**: workflow versionado, con respuesta de evidencia y perfil opcional de compose.
- **Ranking**: el flujo social quedó fuera de alcance; el ranking real se persiste y se muestra en la
  vista de la persona administradora. `difusion-ranking.json` es legacy y no debe usarse.
- **Evidencia**: se consulta por la API de insignias y en la vista de Incentivos; el post queda en el
  chat/canal de Telegram configurado.
- **Idempotencia**: el payload incluye `claveIdempotencia`; el workflow actual no la usa para
  deduplicar. Java evita duplicar el paquete, pero un reintento después de una respuesta perdida
  podría duplicar el post. Si se necesita idempotencia estricta, agregar deduplicación en n8n.
