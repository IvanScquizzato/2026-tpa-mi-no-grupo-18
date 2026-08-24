package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.EnrutadorDePaquetes;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import ar.edu.utn.frba.dds.incentivos.main.repositories.PaqueteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.PaqueteService;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PaqueteServiceImpl implements PaqueteService {

  private final PaqueteRepository repository;
  private final EnrutadorDePaquetes enrutador;

  public PaqueteServiceImpl(PaqueteRepository repository, EnrutadorDePaquetes enrutadorDePaquetes) {
    this.repository = repository;
    this.enrutador = enrutadorDePaquetes;
  }

  @Override
  public void enviarPaquetes() {
    List<IPaquete> paquetes = repository.findAllNoEnviados().stream().sorted(Comparator.comparing(IPaquete::obtenerFecha)).toList();
    paquetes.forEach(paquete ->{
      try{
        enrutador.enviar(paquete);
        repository.eliminar(paquete);
      }
      catch (Exception ignored){}
    });
  }

  @Override
  public void guardarPaquete(IPaquete paquete) {
    repository.guardar(paquete);
  }
}
