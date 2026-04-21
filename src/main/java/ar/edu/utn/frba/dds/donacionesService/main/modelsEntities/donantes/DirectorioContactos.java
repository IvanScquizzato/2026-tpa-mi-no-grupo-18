package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class DirectorioContactos {
    @Getter
    private List<MedioDeContacto> contactos;

    public DirectorioContactos(){
        this.contactos = new ArrayList<>();
    }
    public void agregar(MedioDeContacto c){
        contactos.add(c);
    }
    public MedioDeContacto obtenerPredeterminado(){
        return contactos.getFirst();
    }
}
