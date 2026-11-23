# Guia de Observabilidad en DonaTrack

Este documento resume para que sirve cada tecnologia de observabilidad incorporada al proyecto, lista todos los endpoints disponibles y explica paso a paso como ver graficos de metricas, logs y trazas.

---

## 1. Para que sirve cada tecnologia

La observabilidad se apoya en tres pilares (**metricas**, **logs** y **trazas**) mas una capa de **visualizacion** unificada.

```mermaid
flowchart LR
  subgraph Apps["Microservicios DonaTrack (6 servicios Spring Boot)"]
    A["Spring Boot Actuator\n+ Micrometer"]
    L4J["Logback + Loki4j"]
    TR["Micrometer Tracing\n(OTel / Zipkin)"]
  end

  A -- "scrape cada 5s\n/actuator/prometheus" --> P["Prometheus\n(Metricas)"]
  L4J -- "HTTP push\n/loki/api/v1/push" --> L["Loki\n(Logs)"]
  TR -- "Zipkin spans\n:9411/api/v2/spans" --> T["Tempo\n(Trazas)"]

  P --> G["Grafana\n(http://localhost:3003)"]
  L --> G
  T --> G
```

### Herramientas de infraestructura (contenedores Docker)

| Tecnologia | Rol | Para que sirve |
| :--- | :--- | :--- |
| **Prometheus** | Base de datos de series temporales (metricas) | Consulta periodicamente (cada 5 segundos, configurado en `docker/observabilidad/prometheus/prometheus.yml`) el endpoint `/actuator/prometheus` de cada microservicio y guarda mediciones numericas en el tiempo: consumo de RAM, CPU, cantidad de requests HTTP, latencias, conexiones a MySQL, mensajes en RabbitMQ, hilos y contadores de logs. |
| **Grafana Loki** | Agregador centralizado de logs | Recibe y almacena en un solo lugar las lineas de log que emiten los 6 microservicios. En vez de indexar todo el texto (como Elasticsearch), indexa solo etiquetas livianas (`application` y `level`), lo que reduce el consumo de memoria y permite filtrar rapido por servicio, nivel o palabra clave. |
| **Grafana Tempo** | Almacenamiento de trazas distribuidas | Guarda el recorrido completo de una peticion a traves de multiples microservicios usando `traceId` y `spanId`. Sirve para ver cuanto tardo cada paso entre servicios (por ejemplo, de `front-end-app` a `donaciones-service` y luego a `incentivos-service`). |
| **Grafana** | Interfaz web de visualizacion y analisis | Es el tablero central desde el cual se consultan Prometheus, Loki y Tempo en un mismo lugar. Permite graficar series temporales, armar dashboards, buscar logs y cruzar un log con su traza. Ya viene preconfigurado con los tres datasources en `docker/observabilidad/grafana/provisioning/datasources/datasources.yml` y el dashboard de 4 Golden Signals en `docker/observabilidad/grafana/provisioning/dashboards/donatrack-golden-signals.json`. |

### Librerias integradas en Java (`common-lib`)

| Libreria / Archivo | Para que sirve |
| :--- | :--- |
| **Spring Boot Actuator** | Expone endpoints operativos en cada microservicio: `/actuator/health` (usado por Docker y `autoheal`), `/actuator/info` y `/actuator/prometheus`. |
| **Micrometer + `micrometer-registry-prometheus`** | Recolecta automaticamente metricas de la JVM, Tomcat, Spring MVC, Spring Data, Spring Security, HikariCP, RabbitMQ y Logback, y las expone en formato Prometheus. |
| **Loki4j (`loki-logback-appender`) + `common-lib/src/main/resources/logback-spring.xml`** | Configura Logback para que cada servicio envie sus logs tanto a consola como por HTTP a `http://loki:3100/loki/api/v1/push` con las etiquetas `application` y `level`, e incluyendo `traceId` y `spanId` en cada linea. |
| **Micrometer Tracing (bridge OpenTelemetry + Zipkin exporter)** | Genera y propaga `traceId`/`spanId` entre llamadas y envia los spans a Tempo en `http://tempo:9411/api/v2/spans`. |

### Herramientas complementarias del stack

| Tecnologia | Para que sirve |
| :--- | :--- |
| **RabbitMQ Management** | Consola web del broker de mensajeria para inspeccionar colas, exchanges, mensajes pendientes y consumidores. |
| **Mailpit** | Servidor SMTP de prueba con interfaz web que captura todos los correos enviados por `notificacion-service` sin mandarlos a internet. |
| **Autoheal** | Monitorea los healthchecks de Docker y reinicia automaticamente cualquier contenedor que quede en estado `unhealthy`. |

---

## 2. Tabla de endpoints de cada servicio

### Servicios de observabilidad y soporte

| Servicio | Contenedor | Puerto host -> contenedor | URL principal | Endpoints utiles |
| :--- | :--- | :--- | :--- | :--- |
| **Grafana** | `donatrack-grafana` | `3003 -> 3000` | http://localhost:3003 | `GET http://localhost:3003/d/donatrack-golden-signals/donatrack---4-golden-signals-y-recursos` (dashboard preconfigurado de 4 Golden Signals)<br>`GET http://localhost:3003/explore` (explorar metricas, logs y trazas)<br>`GET http://localhost:3003/dashboards` (lista de dashboards)<br>`GET http://localhost:3003/connections/datasources` (datasources aprovisionados)<br>`GET http://localhost:3003/api/health` (estado de Grafana) |
| **Prometheus** | `donatrack-prometheus` | `9090 -> 9090` | http://localhost:9090 | `GET http://localhost:9090/graph` (consola PromQL y graficos)<br>`GET http://localhost:9090/targets` (verificar que los 6 microservicios esten `UP`)<br>`GET http://localhost:9090/tsdb-status` (total de series activas y cardinalidad)<br>`GET http://localhost:9090/api/v1/targets` (API JSON de targets)<br>`GET http://localhost:9090/api/v1/label/__name__/values` (lista de todas las metricas) |
| **Loki** | `donatrack-loki` | `3100 -> 3100` | http://localhost:3100/ready *(sin UI propia; se usa desde Grafana)* | `GET http://localhost:3100/ready` (estado de disponibilidad)<br>`GET http://localhost:3100/loki/api/v1/labels` (etiquetas indexadas)<br>`GET http://localhost:3100/loki/api/v1/label/application/values` (servicios que enviaron logs)<br>`POST http://loki:3100/loki/api/v1/push` (ingesta interna desde los microservicios) |
| **Tempo** | `donatrack-tempo` | `3200 -> 3200`<br>`9411 -> 9411` | http://localhost:3200/ready *(sin UI propia; se usa desde Grafana)* | `GET http://localhost:3200/ready` (estado de disponibilidad)<br>`GET http://localhost:3200/api/search` (busqueda de trazas por API)<br>`POST http://tempo:9411/api/v2/spans` (ingesta Zipkin interna desde los microservicios) |
| **RabbitMQ Management** | `donatrack-rabbitmq` | `15672 -> 15672`<br>`5672 -> 5672` | http://localhost:15672 *(usuario `guest` / clave `guest`)* | Interfaz web de colas, exchanges y conexiones AMQP |
| **Mailpit** | `donatrack-mailpit` | `8025 -> 8025`<br>`1025 -> 1025` | http://localhost:8025 | Bandeja web de correos interceptados |
| **DonaTrack Front-end** | `donatrack-front-end-app` | `8085 -> 8085` | http://localhost:8085 | Aplicacion web de DonaTrack |

### Endpoints Actuator de los 6 microservicios

| Microservicio (`application` / `job`) | Healthcheck | Metricas Prometheus | Info |
| :--- | :--- | :--- | :--- |
| `donaciones-service` | http://localhost:8080/actuator/health | http://localhost:8080/actuator/prometheus | http://localhost:8080/actuator/info |
| `incentivos-service` | http://localhost:8081/actuator/health | http://localhost:8081/actuator/prometheus | http://localhost:8081/actuator/info |
| `notificacion-service` | http://localhost:8082/actuator/health | http://localhost:8082/actuator/prometheus | http://localhost:8082/actuator/info |
| `logistica-service` | http://localhost:8083/actuator/health | http://localhost:8083/actuator/prometheus | http://localhost:8083/actuator/info |
| `autenticacion-service` | http://localhost:8084/actuator/health | http://localhost:8084/actuator/prometheus | http://localhost:8084/actuator/info |
| `front-end-app` | http://localhost:8085/actuator/health | http://localhost:8085/actuator/prometheus | http://localhost:8085/actuator/info |

---

## 3. Dashboard preconfigurado de DonaTrack (4 Golden Signals)

Grafana ya carga automaticamente el dashboard **DonaTrack - 4 Golden Signals y Recursos** (archivo `docker/observabilidad/grafana/provisioning/dashboards/donatrack-golden-signals.json`):

- **Acceso directo:** http://localhost:3003/d/donatrack-golden-signals/donatrack---4-golden-signals-y-recursos
- **Desde el menu de Grafana:** **Dashboards** -> carpeta **DonaTrack** -> **DonaTrack - 4 Golden Signals y Recursos**.

Incluye 47 paneles organizados en filas (con refresco automatico cada 10s):
1. **Estado de Servicios (UP / DOWN):** indicador verde/rojo para cada uno de los 6 servicios.
2. **Comparativa Global:** Trafico, Latencia promedio, RAM usada (MB) y CPU (%) comparando todos los servicios.
3. **4 Golden Signals por cada servicio** (6 filas dedicadas: `front-end-app`, `donaciones-service`, `incentivos-service`, `logistica-service`, `notificacion-service` y `autenticacion-service`), con 4 graficos lado a lado por servicio:
   - **Trafico:** requests HTTP de negocio por segundo (total y por `method + uri`, excluyendo `/actuator`).
   - **Latencia:** promedio y maximo en milisegundos.
   - **Errores:** tasa de respuestas HTTP `4xx`/`5xx` y logs `ERROR` por segundo.
   - **Saturacion:** RAM usada en MB (eje izquierdo), porcentaje de Heap usado y CPU del proceso en porcentaje (eje derecho).
4. **Infraestructura y Logs Recientes:** conexiones MySQL (HikariCP), mensajes publicados/consumidos en RabbitMQ, hilos JVM activos y panel en vivo de logs `ERROR` y `WARN` desde Loki.

---

## 4. Como armar o consultar un grafico ad-hoc paso a paso (ejemplo: RAM de `donaciones-service`)

Ademas del dashboard ya armado, podes consultar cualquier metrica a demanda desde **Grafana Explore** o directamente desde **Prometheus**.

### Opcion A: Desde Grafana Explore

1. Abrir **http://localhost:3003** en el navegador (entra directo como Admin, sin pantalla de login).
2. Abrir el menu lateral izquierdo y hacer clic en **Explore** (icono de brujula).
3. En el selector de datasource arriba a la izquierda, elegir **Prometheus**.
4. Elegir una de estas dos maneras de armar la consulta:

   **Modo Code (copiar y pegar la consulta PromQL):**
   - En la esquina superior derecha del cuadro de consulta, cambiar el boton **Builder** por **Code**.
   - Pegar esta expresion para ver la RAM total consumida por `donaciones-service` en megabytes (MB):
     ```promql
     sum(jvm_memory_used_bytes{application="donaciones-service"}) / 1024 / 1024
     ```
   - Si queres verla separada entre memoria `heap` y `nonheap`, usar:
     ```promql
     sum by (area) (jvm_memory_used_bytes{application="donaciones-service"}) / 1024 / 1024
     ```

   **Modo Builder (sin escribir PromQL):**
   - En **Metric**, buscar y seleccionar `jvm_memory_used_bytes`.
   - En **Label filters**, elegir `application`, operador `=`, valor `donaciones-service`.
   - Hacer clic en **+ Operations** -> **Aggregations** -> **Sum** (opcionalmente agrupar por `area`).

5. Arriba a la derecha, elegir la ventana de tiempo (por ejemplo `Last 15 minutes` o `Last 1 hour`).
6. Presionar el boton azul **Run query** (o `Shift + Enter`).
7. El grafico aparece inmediatamente en el panel **Graph**. Si queres que se actualice solo mientras usas la app, abri la flecha al lado del boton de refresco (arriba a la derecha) y elegi `5s`.

#### Como guardar un grafico nuevo en un Dashboard en Grafana

1. Desde el menu izquierdo ir a **Dashboards** -> boton **New** -> **New dashboard**.
2. Hacer clic en **Add visualization**.
3. Seleccionar el datasource **Prometheus**.
4. En el panel inferior, cambiar a **Code**, pegar la consulta PromQL (por ejemplo la de RAM) y presionar **Run queries**.
5. En el panel derecho:
   - En **Panel options -> Title**, escribir un titulo (ej. `RAM usada - donaciones-service`).
   - En **Standard options -> Unit**, elegir `Data -> megabytes (MB)` si ya dividiste por `1024 / 1024`, o elegir `bytes (IEC)` si dejaste `sum(jvm_memory_used_bytes{application="donaciones-service"})` sin dividir.
6. Hacer clic en **Apply** (arriba a la derecha) y luego en el icono de guardar (**Save dashboard**).

### Opcion B: Directamente desde Prometheus

1. Abrir **http://localhost:9090/graph**.
2. En el cuadro de texto **Expression**, pegar:
   ```promql
   sum by (area) (jvm_memory_used_bytes{application="donaciones-service"}) / 1024 / 1024
   ```
3. Hacer clic en **Execute**.
4. Hacer clic en la pestaña **Graph** (por defecto Prometheus muestra la pestaña **Table** con el numero instantaneo; cambiando a **Graph** ves la curva en el tiempo).

---

## 5. Recetario de metricas utiles (PromQL listo para copiar)

Todas las consultas siguientes fueron verificadas contra las metricas que exponen actualmente los 6 servicios. Donde figura `application="donaciones-service"`, podes reemplazarlo por cualquiera de los 6 nombres de servicio de la tabla de la seccion 2, o quitar ese filtro para ver todos juntos.

### Memoria RAM (JVM)

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| RAM total (MB) de `donaciones-service` | `sum(jvm_memory_used_bytes{application="donaciones-service"}) / 1024 / 1024` |
| RAM de `donaciones-service` separada en `heap` y `nonheap` (MB) | `sum by (area) (jvm_memory_used_bytes{application="donaciones-service"}) / 1024 / 1024` |
| RAM total (MB) comparando los 6 microservicios en un mismo grafico | `sum by (application) (jvm_memory_used_bytes) / 1024 / 1024` |
| Detalle de cada pool de memoria de `donaciones-service` (MB) | `jvm_memory_used_bytes{application="donaciones-service"} / 1024 / 1024` |
| Porcentaje de Heap usado sobre el maximo disponible por servicio | `(sum by (application) (jvm_memory_used_bytes{area="heap"}) / sum by (application) (jvm_memory_max_bytes{area="heap"})) * 100` |

### CPU

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Porcentaje de CPU usado por `donaciones-service` | `process_cpu_usage{application="donaciones-service"} * 100` |
| Comparacion de CPU (%) entre los 6 microservicios | `process_cpu_usage * 100` |
| CPU total del host/contenedor (%) | `system_cpu_usage * 100` |

### Trafico HTTP y latencias

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Requests por segundo por servicio y endpoint | `sum by (application, method, uri, status) (rate(http_server_requests_seconds_count[1m]))` |
| Requests por segundo solo en `donaciones-service` (sin `/actuator`) | `sum by (method, uri, status) (rate(http_server_requests_seconds_count{application="donaciones-service", uri!~"/actuator.*"}[1m]))` |
| Total acumulado de errores HTTP `4xx` y `5xx` por servicio | `sum by (application, uri, status) (http_server_requests_seconds_count{status=~"4..|5.."})` |
| Latencia promedio (ms) por servicio y endpoint en los ultimos 5 min | `(sum by (application, uri) (rate(http_server_requests_seconds_sum[5m])) / (sum by (application, uri) (rate(http_server_requests_seconds_count[5m])) > 0)) * 1000` |
| Latencia maxima registrada (segundos) por endpoint | `max by (application, uri) (http_server_requests_seconds_max)` |

### Hilos y Garbage Collector

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Cantidad de hilos vivos por microservicio | `jvm_threads_live_threads` |
| Tiempo invertido en pausas de GC por segundo | `sum by (application) (rate(jvm_gc_pause_seconds_sum[5m]))` |

### Base de datos MySQL (HikariCP)

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Conexiones activas en uso por microservicio | `hikaricp_connections_active` |
| Conexiones inactivas disponibles en el pool | `hikaricp_connections_idle` |
| Hilos esperando una conexion libre (deberia ser `0`) | `hikaricp_connections_pending` |

### Mensajeria (RabbitMQ)

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Mensajes publicados por segundo | `sum by (application) (rate(rabbitmq_published_total[1m]))` |
| Mensajes consumidos por segundo | `sum by (application) (rate(rabbitmq_consumed_total[1m]))` |
| Mensajes rechazados o fallidos al publicar | `rabbitmq_rejected_total + rabbitmq_failed_to_publish_total` |

### Logs medidos como metrica y salud del stack

| Que queres ver | Consulta PromQL |
| :--- | :--- |
| Tasa de logs `ERROR` y `WARN` por servicio | `sum by (application, level) (rate(logback_events_total{level=~"error|warn"}[5m]))` |
| Estado de cada microservicio (`1` = arriba, `0` = caido) | `up` |
| Cantidad total de series temporales activas en Prometheus | `count({__name__!=""})` |
| Cantidad de series activas por microservicio | `count by (job) ({__name__!=""})` |

---

## 6. Como ver logs en Loki y trazas en Tempo

### Consultar logs en Loki desde Grafana

1. Ir a **http://localhost:3003** -> menu izquierdo **Explore**.
2. Arriba a la izquierda elegir el datasource **Loki**.
3. Cambiar a **Code** (o usar los filtros de etiquetas en **Builder**) y presionar **Run query**.

Consultas LogQL listas para usar:

| Que queres ver | Consulta LogQL |
| :--- | :--- |
| Todos los logs de `donaciones-service` | `{application="donaciones-service"}` |
| Solo errores (`ERROR`) en todos los microservicios | `{level="ERROR"}` |
| Errores y advertencias de `notificacion-service` | `{application="notificacion-service", level=~"ERROR|WARN"}` |
| Buscar una palabra o evento concreto en un servicio | `{application="logistica-service"} |= "ruta"` |
| Rastrear un `traceId` a traves de los 6 microservicios | `{application=~".+"} |= "<pegar_traceId_aqui>"` |

### Consultar trazas en Tempo desde Grafana

1. En **http://localhost:3003** -> **Explore**, elegir el datasource **Tempo**.
2. En **Query type**:
   - Usar **Search** para filtrar trazas por `Service Name`, `Span Name` o duracion minima.
   - O usar **TraceQL** / pegar un `Trace ID` directo.
3. Si abris un log en **Loki** que contenga un valor en `traceId=...`, Grafana muestra automaticamente el campo derivado **TraceID** con un enlace directo para abrir la traza correspondiente en Tempo (configurado en `datasources.yml`).

> Nota tecnica: el proyecto usa Spring Boot `4.0.5`, version donde las autoconfiguraciones de tracing se modularizaron en starters especificos (`spring-boot-starter-opentelemetry` / `spring-boot-starter-zipkin`). Si al probar peticiones HTTP notas que Tempo aparece vacio aunque los logs en Loki y las metricas en Prometheus funcionen, habra que sumar el starter de tracing de Spring Boot 4 en `common-lib/pom.xml`.

---

## 7. Comandos utiles de Docker Compose

- **Levantar todos los contenedores (sin perder datos ni recompilar):**
  ```powershell
  docker compose up -d
  ```
- **Frenar todos los contenedores al terminar de trabajar (conservando datos):**
  ```powershell
  docker compose stop
  ```
- **Recompilar imagenes tras cambios de codigo Java (conservando la base de datos):**
  ```powershell
  docker compose up -d --build
  ```
- **Reiniciar todo desde cero borrando volumenes de base de datos:**
  ```powershell
  docker compose down -v
  docker compose up -d
  ```
