package ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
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
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private Direccion direccion;

    @Setter(AccessLevel.NONE)
    private List<MedioDeContacto> contactos = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<Donacion> donacionesAsignadas = new ArrayList<>();

    public void agregarContacto(MedioDeContacto contacto) {
        this.contactos.add(contacto);
    }

    public void agregarDonacionAsignada(Donacion donacion) {
        this.donacionesAsignadas.add(donacion);
    }

    public void removerDonacionAsignada(Long donacionId) {
        this.donacionesAsignadas.removeIf(d -> d.getId().equals(donacionId));
    }
}
