package ar.edu.utn.frba.dds.autenticacion.modelEntities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Usuario {
  private Long id;
  private Rol rol;
  private String nombre;
  private String nombreDeUsuario;
  private String contrasenia;
}
