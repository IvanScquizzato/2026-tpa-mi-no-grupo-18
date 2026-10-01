package ar.edu.utn.frba.dds.autenticacion.modelEntities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rol {
  Long id;
  TipoRol tipoRol;
  List<Permisos> permisos;
}
