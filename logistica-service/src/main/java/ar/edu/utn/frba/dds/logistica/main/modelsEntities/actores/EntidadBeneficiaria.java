package ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity("entidadesBeneficiarias")
public class EntidadBeneficiaria {
    @Id
    private Long id;
    private Long idEntidadDonacionesService;
    private String razonSocial;
    private Direccion direccion;

    @Setter(AccessLevel.NONE)
    private List<MedioDeContacto> contactos = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @Reference(lazy = true)
    private List<Donacion> donacionesAsignadas = new ArrayList<>();

    public void agregarContacto(MedioDeContacto contacto) {
        this.contactos.add(contacto);
    }

    public void agregarDonacionAsignada(Donacion donacion) {
        this.donacionesAsignadas.add(donacion);
    }

    public void removerDonacionAsignada(Long idDonacion) {
        this.donacionesAsignadas.removeIf(d -> d.getId().equals(idDonacion));
    }

}
