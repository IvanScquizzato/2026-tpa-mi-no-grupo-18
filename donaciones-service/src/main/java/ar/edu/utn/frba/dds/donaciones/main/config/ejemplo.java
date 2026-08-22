package ar.edu.utn.frba.dds.donaciones.main.config;

public class ejemplo {
}

public class Necesidad{
  List<IObservadorAsignacion> observadores;
  Integer cantidadDonada;

  public void asignarDonacion(Donacion d){
    this.cantidadDonada += d.getCantidad();
    observadores.donacionAgregada(this, d);
  }
}

public class ObservadorServicioExterno implements IObservadorAsignacion{
  IAdapter adapter;

  public void donacionAgregada(Necesidad n, Donacion d){
    if (n.getCantidadDonada() > 5){
      adapter.notificarPorAlcanzarMeta(n, d);
    }
    if (d.getCantidad() > 3){
      adapter.notificarPorDonacionGrande(n, d);
    }
  }
}

public class NecesidadService{

  ...

  public void asignarDonacion(AsignacionRequestDTO request){
    (va a buscar los datos al repository)
    necesidad.asignarDonacion(donacion);
    this.necesidadRepository.guardar(necesidad);
    if (necesidad.getCantidadDonada() > 5){
      (notifica)
    }
    if (donacion.getCantidad() > 3){
      (notifica)
    }
  }
}