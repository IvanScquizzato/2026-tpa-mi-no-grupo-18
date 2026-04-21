package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class DirectorioContactos {
    private List<MedioDeContacto> contactos;

    public DirectorioContactos(){
        this.contactos = List.of();
    }
    public void agregar(MedioDeContacto c){
        contactos.add(c);
    }
    public MedioDeContacto obtenerPredeterminado(){
        return contactos.getFirst();
    }
}
