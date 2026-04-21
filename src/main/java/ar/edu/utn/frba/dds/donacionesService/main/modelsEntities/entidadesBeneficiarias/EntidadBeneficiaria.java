package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
    private String razonSocial;
    private TipoEntidad tipo;
    private String direccion;
    private List<MedioDeContacto> contactos = List.of();
    private List<Necesidad> necesidades = List.of();

    public EntidadBeneficiaria(String razonSocial, TipoEntidad tipo) {
        this.razonSocial = razonSocial;
        this.tipo = tipo;
    }
}
