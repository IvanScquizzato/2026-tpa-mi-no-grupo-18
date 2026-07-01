package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private TipoEntidad tipo;
    private Direccion direccion;
    @Getter(lombok.AccessLevel.NONE)
    private List<MedioDeContacto> contactos = new ArrayList<>();
    @Getter(lombok.AccessLevel.NONE)
    private List<Necesidad> necesidades = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private List<Representante> representantes = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private List<Donacion> donacionesRecibidas = new ArrayList<>();

    public EntidadBeneficiaria(String razonSocial, TipoEntidad tipo) {
        this.razonSocial = razonSocial;
        this.tipo = tipo;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }
    public void agregarRepresentante(Representante representante){
        this.representantes.add(representante);
    }
    public void agregarDonacion(Donacion donacion) {
        this.donacionesRecibidas.add(donacion);
    }

    public void agregarContacto(MedioDeContacto contacto) {
        this.contactos.add(contacto);
    }

    public List<MedioDeContacto> getContactos() {
        return this.contactos;
    }

    public void agregarNecesidad(Necesidad necesidad) {
        this.necesidades.add(necesidad);
    }

    public List<Necesidad> getNecesidades() {
        return this.necesidades;
    }

    public List<Donacion> ultimasDonacionesDelTrimestre() {
        if (this.donacionesRecibidas == null) return Collections.emptyList();

        LocalDate fechaLimite = LocalDate.now().minusMonths(3);
        return donacionesRecibidas.stream().filter(donacion -> donacion.fechaUltimoEstado().isAfter(fechaLimite)).toList();

    }

    public void removerDonacion(Donacion donacion) {
        this.donacionesRecibidas.removeIf(d -> d.getId().equals(donacion.getId()));
    }

}
