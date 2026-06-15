# Diseño de Logística: Gestión de Peso y Volumen (DonaTrack)

Fecha: 2026-06-13
Contexto: Requerimiento de API externa para que las donaciones incluyan peso (kg) y volumen (m3).

## 1. El Problema: UX vs. Precisión Logística
* **Opción A (Carga manual del usuario):** Genera alta fricción (nadie pesa/mide 3 remeras).
* **Opción B (Estimación automática rígida):** Inconsistente (una remera de seda no pesa lo mismo que una campera de nieve).

## 2. La Solución: Enfoque "Packaging-Centric" (Densidad)
Se propone un sistema de **Perfiles Logísticos** basados en la densidad de los materiales, permitiendo automatizar lo estándar y delegar lo excepcional.

### Componentes Técnicos:

#### A. Tipo de Carga (Enum)
Centraliza los factores de densidad y pesos de referencia.
* **PESADA:** Alta densidad (Alimentos, Limpieza, Libros).
* **LIGERA:** Baja densidad (Indumentaria, Ropa de cama).
* **MANUAL:** Variabilidad alta (Muebles, Electrónica grande). Requiere carga manual del usuario.

#### B. Modelo de Datos (Herencia de Metadatos)
* Las `Categorías` definen el `TipoCarga`.
* Las `Subcategorías` heredan este comportamiento de su categoría padre.
* Esto permite escalar el sistema sin definir pesos para cada objeto individual.

#### C. Lógica del Segmentador (`SegmentadorDeFormularioDonacion`)
El segmentador agrupa los bienes y, al ser homogéneos por subcategoría, aplica el cálculo:
1. Si es `PESADA`/`LIGERA`: Calcula `Peso = Cantidad * Factor` y `Volumen = Peso / Densidad`.
2. Si es `MANUAL`: Marca la donación con un flag `requiereValidacionManual`.
3. El usuario **valida o corrige** la sugerencia en el Frontend antes de confirmar.

## 3. Justificación Arquitectónica (Defensa)
1. **Fricción Mínima:** El 90% de las donaciones se calculan solas.
2. **Escalabilidad:** Se definen reglas para 4-5 grupos de densidad, no para 500 subcategorías.
3. **Mantenibilidad:** Los cambios en la API o en los factores de peso se tocan en un solo Enum.
4. **Veracidad:** La validación final del usuario asegura que la API de logística reciba datos correctos incluso en casos borde.
