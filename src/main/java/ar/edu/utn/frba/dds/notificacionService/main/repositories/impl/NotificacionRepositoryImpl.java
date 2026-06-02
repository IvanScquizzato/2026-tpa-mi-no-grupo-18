package ar.edu.utn.frba.dds.notificacionService.main.repositories.impl;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.repositories.NotificacionRepository;
import ar.edu.utn.frba.dds.notificacionService.main.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificacionRepositoryImpl implements NotificacionRepository {
  private List<Notificacion> notificaciones = new ArrayList<>();
  private final GeneradorIdSecuencial generadorIdSecuencial = new GeneradorIdSecuencial();

  @Override
  public void guardar(Notificacion notificacion){
    if(notificacion.getId() == null){
      notificacion.setId(generadorIdSecuencial.siguiente());
      notificaciones.add(notificacion);
    }else{
      this.findById(notificacion.getId()).ifPresent(notificacionSinActualizar -> {
        notificaciones.remove(notificacionSinActualizar);
        notificaciones.add(notificacion);
      });
    }
  }

  private Optional<Notificacion> findById(Long id){
    return notificaciones.stream().filter(notificacion -> notificacion.getId().equals(id)).findFirst();
  }
}
