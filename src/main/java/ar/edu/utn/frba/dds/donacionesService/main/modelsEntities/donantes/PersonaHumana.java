package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class PersonaHumana implements  IDonante{
    private String nombre;
    private String apellido;
    private String documento;
    private Integer edad;
    private Integer dni;
    private Genero genero;
    private String direccion;
    private DirectorioContactos contactos = new DirectorioContactos();


    public PersonaHumana(String nombre, String apellido, String documento) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
    }

    public DirectorioContactos getContactos(){
        return contactos;
    }

}
