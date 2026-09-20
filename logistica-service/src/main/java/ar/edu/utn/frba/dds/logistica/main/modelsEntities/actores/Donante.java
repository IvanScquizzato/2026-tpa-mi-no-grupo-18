package ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Donante {
    private Long id;
    private Long idDonanteDonacionesService;

    @Setter(AccessLevel.NONE)
    private List<MedioDeContacto> contactos = new ArrayList<>();

    public void agregarContacto(MedioDeContacto contacto) {
        this.contactos.add(contacto);
    }
}
