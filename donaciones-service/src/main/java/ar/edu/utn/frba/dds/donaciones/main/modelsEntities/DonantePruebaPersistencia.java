package ar.edu.utn.frba.dds.donaciones.main.modelsEntities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "donante_prueba_persistencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DonantePruebaPersistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", length = 100)
    private String apellido;

    @Column(name = "documento", unique = true, length = 20)
    private String documento;

    @Column(name = "es_activo")
    private Boolean activo;

    public DonantePruebaPersistencia(String nombre, String apellido, String documento, Boolean activo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
        this.activo = activo;
    }
}
