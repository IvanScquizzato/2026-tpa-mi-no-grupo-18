# Automatización n8n — Difusión en redes sociales

Requerimiento del enunciado (Entrega 2, §Incentivos): *"Cada vez que una persona donante obtenga una
insignia, el sistema activará automáticamente un flujo de procesamiento [...] generará una imagen
asociada a la insignia obtenida [y] publicará el contenido en una red social"* — con una herramienta
low-code (n8n).

Los workflows de esta carpeta se recuperaron del volumen Docker local `n8n_data` (contenedor `mi-n8n`)
con `n8n export:workflow`. Antes de esto no estaban versionados.

| Archivo | Workflow | Webhook | Origen en el sistema |
|---|---|---|---|
| `workflows/difusion-insignias.json` | Difusion automatica de insignias | `POST /webhook/insignias` | `incentivos-service` → `PaqueteN8NAdapter` |
| `workflows/difusion-ranking.json`   | Difusion automatica del ranking  | `POST /webhook/ranking`   | `incentivos-service` → ranking mensual (ver *Estado*) |

## Cómo funciona

Ambos flujos tienen la misma forma de 3 nodos:

```
Webhook (POST)  ──►  Edit Fields (arma URL de imagen en Cloudinary)  ──►  Telegram: sendPhoto
```

1. **Webhook**: recibe el JSON desde `incentivos-service`.
2. **Edit Fields**: construye `url_imagen_final`, una URL de *transformación* de Cloudinary
   (cloud `dswyt6cje`) que superpone texto sobre una imagen de fondo ya subida a esa cuenta. La imagen
   se genera on-the-fly al pedir la URL; no hay paso de subida.
3. **Telegram – Send a photo message**: publica la imagen con un caption en el chat `1130130903`
   usando la credencial `Telegram account` (bot token, **no incluido** en el repo).

### Flujo de insignias

Payload esperado (lo arma `GeneradorPaqueteDonanteMisionCompletadaN8N`):

```json
{ "nombreUsuario": "juanperez", "nombreInsignia": "Donante Legendario", "tipoMision": "Racha" }
```

- Fondo según el nombre de la insignia: contiene `legendario` → `bg_oro`; contiene `activo` → `bg_plata`;
  cualquier otro → `bg_bronce`.
- Texto en la imagen: "¡Felicitaciones {nombreUsuario}!", "NUEVA INSIGNIA DESBLOQUEADA",
  `{nombreInsignia}`, "Mision {tipoMision}".
- Caption: `¡Felicitaciones a {nombreUsuario} por haber conseguido la insignia de {nombreInsignia}! 🎉`

Lado Java (envío con reintentos):

```
POST /incentivos-service/difusion/insignia   (DifusionController, body InsigniaObtenidaRequest)
  └─ DifusionServiceImpl → genera PaqueteN8N y lo persiste (tabla paquete, estado PENDIENTE)
EnvioDePaquetesSchedule (cada 60 s)
  └─ PaqueteService.enviarPaquetes → EnrutadorDePaquetes → PaqueteN8NAdapter
       └─ POST ${n8n.webhook.url}; éxito → ENVIADO, error → cantidad_intentos++ (se reintenta)
```

Si n8n está caído, el paquete queda pendiente y el scheduler lo reintenta: el ciclo de vida del
mensaje no depende de que n8n responda en el momento.

### Flujo de ranking

Payload esperado (serialización de `RankingDonantes`):

```json
{
  "periodo": "2026-07",
  "ranking": [
    { "medioContacto": [ { "valor": "juan@mail.com" } ] },
    { "medioContacto": [ { "valor": "ana@mail.com" } ] },
    { "medioContacto": [ { "valor": "luis@mail.com" } ] }
  ]
}
```

Publica una imagen "TOP 3 DONANTES – PERIODO {periodo}" (fondo `bg_ranking`) con los 3 primeros;
muestra `-` si hay menos de 3. Identifica a cada donante por `medioContacto[0].valor`.

> ⚠️ Este es el formato de julio de 2026. Hoy `RankingDonantes.ranking` es `List<DonanteEnRanking>`
> (`{ donante, puesto }`), así que al reconectarlo hay que mandar un DTO con la forma de arriba o
> cambiar las expresiones del workflow a `ranking[i].donante.medioContacto[0].valor`.

## Levantar n8n e importar los flujos

```bash
docker run -d --name mi-n8n -p 5678:5678 -v n8n_data:/home/node/.n8n n8nio/n8n

# importar (desde la raíz del repo)
docker cp n8n/workflows mi-n8n:/tmp/workflows
docker exec mi-n8n n8n import:workflow --separate --input=/tmp/workflows
```

Después, en la UI (http://localhost:5678):

1. Crear la credencial **Telegram API** con el token del bot (pedírselo a quien tenga el bot, o crear
   uno nuevo con @BotFather) y asignarla al nodo *Send a photo message* de cada flujo.
2. Revisar `chatId` si se publica en otro chat/canal.
3. Activar ambos workflows (las URLs de producción son `/webhook/...`; las de prueba `/webhook-test/...`).

Las imágenes de fondo (`bg_oro`, `bg_plata`, `bg_bronce`, `bg_ranking`) viven en la cuenta de Cloudinary;
si se usa otra cuenta hay que subirlas con esos *public IDs* y cambiar el cloud name en *Edit Fields*.

### Conectar incentivos-service

```bash
# incentivos-service corriendo en el host
N8N_WEBHOOK_URL=http://localhost:5678/webhook/insignias
# incentivos-service dentro de Docker (bridge por defecto), como en la prueba original
N8N_WEBHOOK_URL=http://172.17.0.1:5678/webhook/insignias
```

Si no se define, `application.yml` usa `http://localhost:9999/dummy-endpoint` y los paquetes quedan
reintentándose.

Prueba manual:

```bash
curl -X POST http://localhost:5678/webhook/insignias -H 'Content-Type: application/json' \
  -d '{"nombreUsuario":"juanperez","nombreInsignia":"Donante Legendario","tipoMision":"Racha"}'
```

## Volver a exportar tras cambios en la UI

```bash
docker exec mi-n8n n8n export:workflow --all --pretty --separate --output=/tmp/export/
docker cp mi-n8n:/tmp/export/. n8n/workflows/   # renombrar y quitar "shared"/metadatos antes de commitear
```

No exportar credenciales (`export:credentials`) al repo.

## Estado / pendientes

- **Insignias**: integrado de punta a punta (probado contra n8n el 2026-05-25, commit `4d98b3b`).
- **Ranking**: el workflow existe y estuvo activo, pero el envío desde Java se perdió en el refactor
  de desacople (commits `4cfe07c`/`a83262c`, agosto 2026): ya no existe `difundirRankingMensual` ni la
  property `n8n.ranking-url` (`N8N_RANKING_WEBHOOK_URL`). Además `GenerarRankingSchedule` no es un
  `@Component` y su cron `* * * 1 * ?` se dispara cada segundo del día 1. La versión original está en el
  commit `50b7062`.
- n8n no está en `docker-compose.yml`.
