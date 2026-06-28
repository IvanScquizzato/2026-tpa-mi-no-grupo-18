# 🗄️ Planificación de la Persistencia (Incentivos Service)

Este documento detalla cómo migrar el modelo actual de categorías y misiones (hoy en memoria) a una base de datos relacional utilizando **JPA / Hibernate**.

---

## 1. Diseño de Tablas y Relaciones (Modelo Físico)

Para persistir las categorías y las misiones se estructuran dos tablas principales. Como la clase `Mision` es una lista enlazada, se modela mediante relaciones auto-referenciales (Foreign Keys que apuntan a la misma tabla `misiones`).

### Tabla `categorias_donantes`
Representa los distintos niveles o estados que puede tener un donante.

| id (PK) | nombre (VARCHAR) | cantidad_de_misiones_a_completar (INT) | primera_mision_id (FK) |
| :--- | :--- | :--- | :--- |
| **1** | COLABORADOR_ACTIVO | 2 | 101 |
| **2** | COLABORADOR_LEYENDA | 3 | 103 |

> [!NOTE]
> `primera_mision_id` apunta al inicio de la lista enlazada de misiones que un donante en esta categoría debe comenzar a resolver.

---

### Tabla `misiones`
Representa los desafíos individuales. Soporta herencia (por ejemplo, `MisionDonacionesExitosas`, `MisionPuntos`, etc.) mediante una columna discriminadora.

| id (PK) | tipo_mision (VARCHAR) | nombre (VARCHAR) | categoria_id (FK) | mision_anterior_id (FK) | mision_siguiente_id (FK) | parametro_mision (DOUBLE) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **101** | DonacionesExitosas | Misión Novato | 1 | *NULL* | 102 | 1.0 |
| **102** | DonacionesExitosas | Misión Avanzado | 1 | 101 | *NULL* | 5.0 |
| **103** | DonacionesExitosas | Leyenda Inicial | 2 | *NULL* | *NULL* | 10.0 |

---

## 2. Mapeo de Entidades (Java + JPA)

A continuación se muestra el mapeo de clases en Java utilizando las anotaciones estándar de persistencia:

```java
package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import javax.persistence.*;

@Entity
@Table(name = "categorias_donantes")
public class CategoriaDonante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nombre;
    private Integer cantidadDeMisionesACompletar;

    @OneToOne
    @JoinColumn(name = "primera_mision_id")
    private Mision primeraMision;
}
```

```java
package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import javax.persistence.*;

@Entity
@Table(name = "misiones")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_mision")
public abstract class Mision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @OneToOne
    @JoinColumn(name = "mision_anterior_id")
    private Mision misionAnterior;

    @OneToOne
    @JoinColumn(name = "mision_siguiente_id")
    private Mision misionSiguiente;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private CategoriaDonante categoria;
}
```

---

## 3. ¿Cómo definir y cargar las misiones en producción?

Dado que las categorías y las misiones son datos de configuración maestros (no cambian constantemente por operaciones comunes del usuario), se plantean dos estrategias para crearlas:

### Estrategia A: Migración de Base de Datos (Seeds SQL)
Se configuran mediante scripts SQL iniciales de migración (usando **Flyway** o **Liquibase**) que se ejecutan al desplegar el servicio.
* **Ventaja:** Los datos de configuración iniciales quedan versionados en Git junto al código.
* **Ejemplo de Script Flyway (`V2__insert_misiones.sql`):**
  ```sql
  INSERT INTO categorias_donantes (id, nombre, cantidad_de_misiones_a_completar) 
  VALUES (1, 'COLABORADOR_ACTIVO', 2);
  
  INSERT INTO misiones (id, tipo_mision, nombre, categoria_id, mision_anterior_id, mision_siguiente_id) 
  VALUES (101, 'DonacionesExitosas', 'Mision Novato', 1, NULL, NULL);
  ```

### Estrategia B: Endpoints ABM (Panel de Administración)
Se expone un set de controladores REST en el servicio para que administradores del sistema o sistemas externos creen categorías y misiones dinámicamente en caliente.
* **Endpoints a definir:**
  * `POST /admin/categorias` (Crea una nueva categoría).
  * `POST /admin/misiones` (Crea una misión y la enlaza a la categoría o a la misión anterior/siguiente).
