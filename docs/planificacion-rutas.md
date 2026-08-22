# 📦 Documentación Técnica: Planificación de Rutas y Logística

Este documento detalla la arquitectura, el modelo de dominio, el patrón Adapter, la máquina de estados sin locks, el flujo de ejecución línea por línea, y la guía de pruebas para el microservicio **`logistica-service`**.

---

## 📑 Tabla de Contenidos
1. [Arquitectura General (Adapter + Dominio Rico)](#1-arquitectura-general-adapter--dominio-rico)
2. [Máquina de Estados de Donación (Sin Locks)](#2-máquina-de-estados-de-donación-sin-locks)
3. [Flujo Completo Línea por Línea](#3-flujo-completo-línea-por-línea)
   - [Fase 1: Generación y Envío de Rutas](#fase-1-generación-y-envío-de-rutas)
   - [Fase 2: Recepción y Asignación (Webhook / Polling)](#fase-2-recepción-y-asignación-webhook--polling)
4. [Manejo Asincrónico: Explicación de HTTP `202 Accepted`](#4-manejo-asincrónico-explicación-de-http-202-accepted)
5. [Estrategia de Testing con Mockito](#5-estrategia-de-testing-con-mockito)
6. [Guía de Ejecución Local y Pruebas con ngrok](#6-guía-de-ejecución-local-y-pruebas-con-ngrok)
7. [Diagrama de Dominio (PlantUML)](#7-diagrama-de-dominio-plantuml)

---

## 1. Arquitectura General (Adapter + Dominio Rico)

La solución desacopla las responsabilidades en 3 capas bien delimitadas:

```
┌────────────────────────────────────────────────────────┐
│               Servicio de Aplicación                   │
│          (PlanificadorDeRutasServiceImpl)              │
│  - Coordina persistencia                               │
│  - Orquesta invocaciones entre dominio y adapter       │
└───────────────┬────────────────────────┬───────────────┘
                │                        │
                ▼                        ▼
┌──────────────────────────────┐  ┌──────────────────────────────┐
│       Objeto de Dominio      │  │     Adapter de Infraestructura│
│ (PlanificadorDeRutasDeEntrega│  │ (OptimizadorRutasRestAdapter)│
│  - Algoritmo de empaquetado  │  │  - Llamadas HTTP RestTemplate│
│  - Fraccionamiento por carga │  │  - Headers y ApiKey (Bearer) │
│  - Creación de Ruta / Parada │  │  - Reintentos con Backoff Exp│
└──────────────────────────────┘  └──────────────────────────────┘
```

---

## 2. Máquina de Estados de Donación (Sin Locks)

Para evitar el uso de primitivas de sincronización (`ReentrantLock`), el ciclo de vida de la donación en logística se modela como una máquina de estados determinística:

### Estados (`TipoDeEstadoDonacion`):
* `PENDIENTE_DE_PESAJE`: Estado inicial al recibirse. Requiere peso y volumen.
* `LISTA_PARA_PLANIFICAR`: Pesada y disponible para ser considerada en una ruta.
* `EN_PLANIFICACION`: Enviada a la API externa de optimización. **No es tomada por corridas concurrentes del scheduler.**
* `ASIGNADA_A_RUTA`: Optimizada y vinculada a una parada y camión.
* `ENTREGADA`: Recibida exitosamente por la entidad beneficiaria.

### Transiciones Legales (`Donacion.java`):
```java
public Boolean puedeCambiarDeEstado(TipoDeEstadoDonacion nuevoEstado) {
    return switch (this.estado) {
        case PENDIENTE_DE_PESAJE -> nuevoEstado == TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR;
        case LISTA_PARA_PLANIFICAR -> nuevoEstado == TipoDeEstadoDonacion.EN_PLANIFICACION;
        case EN_PLANIFICACION -> nuevoEstado == TipoDeEstadoDonacion.ASIGNADA_A_RUTA 
                              || nuevoEstado == TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR;
        case ASIGNADA_A_RUTA -> nuevoEstado == TipoDeEstadoDonacion.ENTREGADA 
                             || nuevoEstado == TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR;
        case ENTREGADA -> false;
    };
}
```

---

## 3. Flujo Completo Línea por Línea

```mermaid
sequenceDiagram
    autonumber
    participant Sch as RutasScheduler
    participant Svc as PlanificadorDeRutasServiceImpl
    participant Dom as PlanificadorDeRutasDeEntrega
    participant Don as Donacion
    participant Rep as Repositorios
    participant Ada as OptimizadorRutasRestAdapter
    participant API as API Externa Optimizador

    Note over Sch,API: FASE 1: GENERACIÓN Y ENVÍO
    Sch->>Svc: generarRutas()
    Svc->>Rep: camionRepository.findAll() / entidadBeneficiariaRepository.findAll()
    Svc->>Dom: generarLotes(camiones, entidades)
    Dom-->>Svc: List<PlanificadorRutaRequest>
    loop Por cada lote
        Svc->>Dom: solicitarPlanificacion(...)
        Dom->>Ada: solicitarPlanificacion(apiRequest)
        Ada->>API: POST /v1/plan-route (HTTP 202 Accepted)
        Svc->>Rep: planificadorRutasRepository.guardar(req)
        Svc->>Don: cambiarEstado(EN_PLANIFICACION)
        Svc->>Rep: donacionRepository.guardar(donacion)
    end

    Note over Sch,API: FASE 2: RECEPCIÓN Y ASIGNACIÓN (Webhook o Polling)
    API-->>Svc: procesarRutas(RoutingResult)
    Svc->>Rep: planificadorRutasRepository.findById(requestId)
    loop Por cada ruta calculada
        Svc->>Dom: crearEntrega(...) -> crearParada(...)
        Svc->>Don: cambiarEstado(ASIGNADA_A_RUTA)
        Svc->>Rep: donacionRepository.guardar(d)
        Svc->>Rep: entregaRepository.guardar(entrega)
        Svc->>Dom: crearRuta(...)
        Svc->>Rep: rutaRepository.guardar(ruta)
        Svc->>Rep: camion.agregarRuta(ruta) -> camionRepository.guardar(camion)
    end
    Svc->>Rep: planificadorRutasRepository.eliminar(requestId)
```

---

### FASE 1: Generación y Envío de Rutas

#### 1. RutasScheduler.java
```java
15:     @Scheduled(initialDelay = 5000, fixedDelay = 5000)
16:     public void generarRutas(){
17:         System.out.println("generando rutas");
18:         planificadorDeRutasService.generarRutas();
19:     }
```
* **Línea 15:** Dispara la tarea periódicamente en segundo plano.
* **Línea 18:** Invoca a `generarRutas()` del servicio.

#### 2. PlanificadorDeRutasServiceImpl.java (`generarRutas`)
```java
174:     @Override
175:     public void generarRutas() {
176:         List<Camion> camiones = camionRepository.findAll();
177:         List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();
178: 
179:         // 1. El objeto de dominio se encarga de generar los lotes
180:         List<PlanificadorRutaRequest> requestsApiRutas = planificadorDominio.generarLotes(camiones, entidadesBeneficiarias);
181: 
182:         // 2. El Service le pide al dominio que se comunique con la API mediante su adapter
183:         requestsApiRutas.forEach(planificadorRutaRequest -> {
184:             planificadorDominio.solicitarPlanificacion(
185:                     planificadorRutaRequest,
186:                     horarioComienzo,
187:                     horarioFin,
188:                     warehouseLatitude,
189:                     warehouseLongitude,
190:                     warehouseAddress
191:             );
192: 
193:             planificadorRutasRepository.guardar(planificadorRutaRequest);
194: 
195:             // Las donaciones pasan a estado EN_PLANIFICACION para evitar concurrencia sin locks
196:             planificadorRutaRequest.getDeliveriesYDonaciones().forEach(d ->
197:                     d.getDonaciones().forEach(donacion -> {
198:                         donacion.cambiarEstado(TipoDeEstadoDonacion.EN_PLANIFICACION);
199:                         donacionRepository.guardar(donacion);
200:                     })
201:             );
202:         });
```
* **Líneas 176–177:** Recupera camiones y entidades con donaciones.
* **Línea 180:** El dominio calcula la partición de lotes respetando pesos y volúmenes.
* **Líneas 184–191:** El dominio construye el request técnico y llama al adapter (`POST /v1/plan-route`).
* **Línea 193:** Persiste el lote en `planificadorRutasRepository`.
* **Líneas 198–199:** Transiciona las donaciones a `EN_PLANIFICACION` para que queden bloqueadas lógicamente sin locks.

#### 3. PlanificadorDeRutasDeEntrega.java (`generarLotes`)
```java
38:     public List<PlanificadorRutaRequest> generarLotes(List<Camion> camiones, List<EntidadBeneficiaria> entidadesBeneficiarias) {
40:         List<Truck> trucks = camiones.stream().map(this::toDtoTruck).toList();
41:         List<DeliveryYDonaciones> deliveries = new ArrayList<>();
42:         for (EntidadBeneficiaria entidad : entidadesBeneficiarias) {
46:             for (Donacion donacion : entidad.getDonacionesAsignadas().stream().filter(Donacion::estaListaParaPlanificar).toList()) {
49:                 if (camiones.stream().anyMatch(c ->
50:                         c.getCapacidadEnKg() >= finalPeso + donacion.getPesoKg()
51:                                 && c.getVolumen() >= finalVolumen + donacion.getVolumen())) {
52:                     donacionesParaDelivery.add(donacion);
54:                 } else {
56:                     // Fraccionamiento por exceso de capacidad
58:                     deliveries.add(new DeliveryYDonaciones(toDtoDelivery(entidad, donacionesParaDelivery), donacionesParaDelivery));
62:                     donacionesParaDelivery = new ArrayList<>();
63:                     donacionesParaDelivery.add(donacion);
65:                 }
66:             }
74:         // Corte por maximoPorLote
77:         int siguienteCorte = Math.min(maximoPorLote, espacioRestante);
78:         requests.add(new PlanificadorRutaRequest(UUID.randomUUID().toString(), deliveries.subList(...), trucks));
85:         return requests;
86:     }
```
* **Línea 46:** Filtra donaciones en estado `LISTA_PARA_PLANIFICAR`.
* **Líneas 49–51:** Valida si el paquete acumulado entra en algún camión.
* **Líneas 56–65:** Fracciona en entregas independientes si supera la capacidad de la flota.
* **Líneas 74–84:** Divide en lotes de tamaño máximo configurado.

---

### FASE 2: Recepción y Asignación (Webhook / Polling)

#### 4. Polling de Respaldo (`tratarPedidosNoRecibidos`)
```java
140:     @Override
141:     public void tratarPedidosNoRecibidos() {
142:         planificadorRutasRepository.findAll().forEach(p -> {
144:             PollingRoutingResult result = planificadorDominio.consultarEstado(p.getRequestId());
145:             if (result != null) {
147:                 if ("COMPLETED".equals(result.status())) {
148:                     this.procesarRutas(this.toDtoRoutingResult(result, p.getRequestId()));
149:                 } else if ("FAILED".equals(result.status())) {
151:                     p.getDeliveriesYDonaciones().forEach(d -> pasarPedirRutaATrue(d.getDonaciones()));
152:                     planificadorRutasRepository.eliminar(p.getRequestId());
153:                 }
154:             }
155:         });
156:     }
```
* **Línea 144:** Consulta `GET /v1/plan-route/{id}` vía adapter.
* **Línea 148:** Si terminó, procesa las rutas.
* **Línea 151:** Si falló, revierte las donaciones a `LISTA_PARA_PLANIFICAR`.

#### 5. Procesamiento y Asignación (`procesarRutas`)
```java
78:     @Override
79:     @Async
80:     public void procesarRutas(RoutingResult rutas) {
81:         PlanificadorRutaRequest planificadorRutaRequest = planificadorRutasRepository.findById(rutas.request_id()).orElse(null);
82:         if (planificadorRutaRequest == null) return; // Idempotencia
87:         rutas.data().routes().forEach(route -> {
88:             List<Parada> paradas = new ArrayList<>();
90:             route.stops().forEach(stop -> {
96:                 Entrega entrega = planificadorDominio.crearEntrega(deliveryActual.getDelivery(), deliveryActual.getDonaciones());
97:                 Parada parada = planificadorDominio.crearParada(stop, entrega);
98:                 paradas.add(parada);
103:                 d.cambiarEstado(TipoDeEstadoDonacion.ASIGNADA_A_RUTA);
108:                 entregaRepository.guardar(entrega);
110:             });
112:             Ruta ruta = planificadorDominio.crearRuta(route, paradas);
113:             rutaRepository.guardar(ruta);
116:             camion.agregarRuta(ruta);
117:             camionRepository.guardar(camion);
119:         });
121:         tratarNoAsignados(rutas.data().unassignedDeliveries(), deliveriesYDonaciones);
122:         planificadorRutasRepository.eliminar(rutas.request_id());
123:     }
```
* **Líneas 81–83:** Garantiza idempotencia ante llamadas duplicadas.
* **Líneas 96–113:** Construye entidades de negocio (`Entrega`, `Parada`, `Ruta` con estado inicial `RUTA_ASIGNADA`).
* **Líneas 103:** Cambia el estado de las donaciones a `ASIGNADA_A_RUTA`.
* **Líneas 116–117:** Vincula la ruta al camión correspondiente.

---

## 4. Manejo Asincrónico: Explicación de HTTP `202 Accepted`

Al hacer `POST /v1/plan-route`, el optimizador externo responde con:
```json
HTTP/1.1 202 Accepted
{
  "requestId": "550e8400-e29b-41d4-a716-441655240000",
  "status": "PENDING"
}
```

### ¿Por qué `202 Accepted` y no `200 OK`?
1. El cálculo de optimización de rutas (VRP) es intensivo en cómputo y toma varios segundos.
2. La API **no bloquea la conexión HTTP**. Devuelve `202 Accepted` para confirmar que el trabajo fue encolado.
3. El resultado se entrega posteriormente por:
   - **Webhook:** `POST https://tu-ngrok.ngrok-free.app/` (`200 OK` con `RoutingResult`).
   - **Polling:** `GET /v1/plan-route/{id}` (`200 OK` con `status: "COMPLETED"`).

---

## 5. Estrategia de Testing con Mockito

La suite de pruebas aísla perfectamente las responsabilidades:

### 1. `PlanificadorDeRutasServiceImplTest.java` (Test del Servicio)
Mockea `@Mock private OptimizadorRutasAdapter optimizadorRutasAdapter;` para verificar la lógica de negocio sin depender de HTTP:
```java
@ExtendWith(MockitoExtension.class)
class PlanificadorDeRutasServiceImplTest {
    @Mock private CamionRepository camionRepository;
    @Mock private PlanificadorRutasRepository planificadorRutasRepository;
    @Mock private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    @Mock private DonacionRepository donacionRepository;
    @Mock private EntregaRepository entregaRepository;
    @Mock private RutaRepository rutaRepository;
    @Mock private OptimizadorRutasAdapter optimizadorRutasAdapter;

    @Test
    void generarRutas_EnviaPeticionYGestionaLasEntidades() {
        // Arrange...
        service.generarRutas();
        // Assert: verifica guardado en repo y llamada al adapter mockeado
        verify(optimizadorRutasAdapter, times(1)).solicitarPlanificacion(any(RequestApiRutas.class));
    }
}
```

### 2. `OptimizadorRutasRestAdapterTest.java` (Test del Adapter)
Mockea `@Mock private RestTemplate restTemplate;` para validar headers Bearer, serialización JSON y reintentos con backoff exponencial:
```java
@Test
void comunicarseConApi_ReintentaAnteError5xx() {
    when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class)))
            .thenThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR))
            .thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE))
            .thenReturn(ResponseEntity.ok().build());

    adapter.solicitarPlanificacion(request);
    verify(restTemplate, times(3)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));
}
```

---

## 6. Guía de Ejecución Local y Pruebas con ngrok

### Opción A: Correr todo en Docker Compose
```powershell
docker compose up --build -d
# Ver logs en vivo de los 3 microservicios:
docker compose logs -f donaciones-service logistica-service incentivos-service
```

### Opción B: Correr `logistica-service` con Maven y ngrok
1. **Abrir túnel ngrok al puerto de Logística (8083):**
   ```powershell
   ngrok http 8083
   ```
2. **Levantar el microservicio desde terminal:**
   ```powershell
   mvn spring-boot:run -pl logistica-service -Dspring-boot.run.arguments="--rutasApi.clientSecret=3aa60bd2cc0f1179b77975f3bcbeefd396057109005ac02bc36f56f43fc70172 --rutasApi.apiKey=98694e63-4b6b-4b96-b6c5-8a2ba8bc8047"
   ```
3. **Inspeccionar Webhooks en vivo:**
   Abrir en navegador: [http://127.0.0.1:4040](http://127.0.0.1:4040).

---

## 7. Diagrama de Dominio (PlantUML)

Ubicado en [`docs/logistica.puml`](file:///C:/Users/Usuario/Desktop/3%20A%C3%91O/Dise%C3%B1o/2026-tpa-mi-no-grupo-18-1/docs/logistica.puml):

```plantuml
@startuml
class Camion {
  -Long id
  -String patente
  -Double capacidadEnKg
  -Double volumen
  -Double altura
  -Boolean estaEnDeposito
  -List<Ruta> ruta
  -String nombreChofer
}

class Ruta {
  -Long id
  -Double distanciaARecorrer
  -LocalDateTime fechaDeComienzoDeViaje
  -LocalDateTime fechaFinDeViaje
  -List<Parada> parada
  -List<EstadoDeLaRuta> estadosDeLaRuta
}

class Parada {
  -Long id
  -Integer numeroDeParada
  -LocalDateTime fechaEntrega
  -EntregaODelivery entregas
}

class EntregaODelivery {
  -Long id
  -String direccionEntidad
  -Double latitud
  -Double longitud
  -Boolean fueRecibidoPorLaEntidad
  -List<Donacion> donacionesAEntregar
  -List<EstadoEntrega> estadosEntrega
}

class Donacion {
  -Long id
  -Long donanteId
  -String subcategoria
  -LocalDate fechaVencimiento
  -Double pesoKg
  -Double volumen
  -TipoDeEstadoDonacion estado
  +puedeCambiarDeEstado(TipoDeEstadoDonacion): Boolean
  +cambiarEstado(TipoDeEstadoDonacion): boolean
  +estaListaParaPlanificar(): boolean
  +requierePesaje(): boolean
  +registrarPesaje(Double, Double): void
}

enum TipoDeEstadoDonacion {
  PENDIENTE_DE_PESAJE
  LISTA_PARA_PLANIFICAR
  EN_PLANIFICACION
  ASIGNADA_A_RUTA
  ENTREGADA
}

class PlanificadorDeRutasDeEntrega {
  -OptimizadorRutasAdapter optimizadorRutasAdapter
  -int maximoPorLote
  +generarLotes(List<Camion>, List<EntidadBeneficiaria>): List<PlanificadorRutaRequest>
  +solicitarPlanificacion(PlanificadorRutaRequest, ...): void
  +consultarEstado(String): PollingRoutingResult
  +crearRuta(RoutePlan, List<Parada>): Ruta
  +crearParada(StopPlan, Entrega): Parada
  +crearEntrega(Delivery, List<Donacion>): Entrega
}

interface OptimizadorRutasAdapter {
  +solicitarPlanificacion(RequestApiRutas): void
  +consultarEstado(String): PollingRoutingResult
}

Camion --> "*" Ruta
Ruta --> "*" Parada
Parada --> "*" EntregaODelivery
EntregaODelivery --> "*" Donacion
Donacion --> TipoDeEstadoDonacion
PlanificadorDeRutasDeEntrega --> OptimizadorRutasAdapter
@enduml
```