package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.matcheadorDonaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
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
public class MatcheoSugerido {
    private Long id;
    private Long idDonacion;
    private List<EntidadBeneficiaria> entidadesSugeridas = new ArrayList<>();
    private Boolean yaFueSeleccionadoPorElAdministrador = false;

    public MatcheoSugerido(Long idDonacion, List<EntidadBeneficiaria> entidadesSugeridas) {
        this.idDonacion = idDonacion;
        this.entidadesSugeridas = entidadesSugeridas;
        this.yaFueSeleccionadoPorElAdministrador = false;
    }
}
