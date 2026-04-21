package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class PersonaJuridica {
    private String razonSocial;
    private String cuit;
    private TipoPersonaJuridica tipo;

    private DirectorioContactos contactos = new DirectorioContactos();

    public PersonaJuridica(String razonSocial, String cuit) {
        this.razonSocial = razonSocial;
        this.cuit = cuit;
    }

    public DirectorioContactos getContactos(){
        return contactos;
    }
}
