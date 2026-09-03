package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MedioDeContacto{

	private TipoDeContacto tipoDeContacto;
	private String valorDelContacto;
	private Boolean esPreferido; //no se si tiene sentido este atributo acá
}
