package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class PersonaJuridica implements IDonante{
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
