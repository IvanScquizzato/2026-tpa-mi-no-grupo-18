# Progreso DonaTrack - Entrega 3: Servicio de Logística
**Fecha:** 15 de Junio de 2026

## 1. Análisis y Planificación
- Se analizaron los requerimientos de la Entrega 3 (Logística, n8n, RabbitMQ).
- Se realizó una división equitativa de tareas para 6 personas.
- Se definió la estrategia de comunicación bidireccional entre Donaciones y Logística (Sincrónica via REST para asignaciones, Asincrónica via RabbitMQ para notificaciones).

## 2. Implementación de Logística (`logisticaService`)
- **Modelo de Dominio:** Implementación completa con Lombok (`Camion`, `Ruta`, `Parada`, `EntregaODelivery`, `Donacion`, `Ubicacion`).
- **Gestión de Camiones:** CRUD completo implementado (DTOs, Repository in-memory, Service, Controller). Se agregaron campos de GPS (`latitud`, `longitud`, `direccion`).
- **Configuración:**
    - Puerto fijado en `8083`.
    - Perfil `logistica` activo por defecto.
    - `DataInitializer` cargando 2 camiones de prueba.
    - Colección de Postman generada en `/postman`.

## 3. Integración Donaciones -> Logística
- **Contrato de API:** Creado `DonacionAsignadaController` en Logística para recibir "necesidades de transporte".
- **Cliente REST:** Actualizado `LogisticaRestAdapter` en Donaciones para enviar:
    - ID Donación y Entidad.
    - Cantidad total de bienes.
    - Fecha de vencimiento más próxima (calculada con Stream).
    - Coordenadas de destino.

## 4. Estado Actual y Pendientes
- **Bug Fixes:**
    - **404 Not Found:** Resuelto estandarizando todas las rutas bajo el prefijo `/logistica-service` y ajustando el `application-donaciones.yaml`.
    - **500 NPE (NullPointerException):** Resuelto cambiando tipos primitivos `double` a `Double` en `Direccion.java` y agregando validaciones de nulidad en `RecepcionDonacionServiceImpl`.
- **Pendiente Mañana:**
    - Validar en vivo la recepción de la donación (ahora con datos seguros).
    - Implementar el `RutaController` para el ciclo de vida del viaje.
    - Comenzar con el Planificador de Rutas (Persona 2).
    - Configurar RabbitMQ para Notificaciones (Persona 4).

---
*Fin de sesión 15/06/2026*
