# 001 — Actualización en tiempo real para incentivos, misiones, categoría

- **Fecha:** 2026-11-21
- **Estado:** aceptada
- **Reemplaza a:** —

## Contexto

Se precisa que la vista de incentivos se actualice en tiempo real para el usuario. Cuando el admin asigne una donación a su nombre, esto debe impactar.

## Opciones

1. Polling (200 ms): cada 200 ms el cliente pide al servidor si hay cambios.
2. Rabbit + webSocket: se precisa el web socket para impactar la actualización en el cliente.
3. SSE: Server-Sent Events, para comunicación unidireccional del servidor al cliente con una conexión abierta.

## Decisión

Opción 2. Rabbit + WebSocket.

## Consecuencias

- (+) Actualización en tiempo real.
- (+) Escalabilidad.
- (+) menor complejidad de implementación
- (+) Experiencia de usuario, comunicación bidireccional
- (+) Resiliencia, en caso de fallar, el usuario podría reconectarse manualmente
- (-) **Acoplamiento** bidireccional entre el front y el back
- (+) Un sólo emisor del evento.
- (+) Comunicación bidireccional, el usuario podría pedir reconexión en caso de fallar.
- (+) En caso de precisar una actualización en tiempo real en otro lugar, se reutilizar web socket, no hay que hacer a mano todo como sí era el caso del SSE.

## Descartado

Polling: muchas requests, degradación del sistema.
SSE: es más simple para un canal unidireccional, pero en este proyecto implica escribir el registry de emisores desde cero; se prefiere reutilizar el stack WebSocket/STOMP ya configurado.
