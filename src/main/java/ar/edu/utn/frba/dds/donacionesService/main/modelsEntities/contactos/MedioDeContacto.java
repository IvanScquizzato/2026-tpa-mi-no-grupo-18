package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
abstract public class MedioDeContacto {
	@Getter
	protected String valor;

	public abstract void notificar(String mensaje);
}
