package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class PersonaHumana implements  IDonante{
    private String nombre;
    private String apellido;
    private Integer edad;
    private String dni;
    private Genero genero;
    private String direccion;
    private DirectorioContactos contactos = new DirectorioContactos();


    public PersonaHumana(String nombre, String apellido, String dni) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
    }

    public DirectorioContactos getContactos(){
        return contactos;
    }

}
