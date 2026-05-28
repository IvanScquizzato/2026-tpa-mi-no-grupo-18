package ar.edu.utn.frba.dds.donacionesService.main.services.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonanteServiceImpl implements DonanteService {

  private final DonanteRepository donanteRepository;

  public DonanteServiceImpl(DonanteRepository donanteRepository) {
    this.donanteRepository = donanteRepository;
  }

  //Get de todos los donantes
  @Override
  public List<DonanteResponse> obtenerTodos(){
    return donanteRepository.findAll().stream().map(this::mapear).collect(Collectors.toList());
  }


  private DonanteResponse mapear(Donante donante){
    String nombre;
    String tipo;
    if (donante.getDatosDePersonaHumana() != null) {
      nombre = donante.getDatosDePersonaHumana().getNombre() + " " + donante.getDatosDePersonaHumana().getApellido();
      tipo = "HUMANA";
    } else if (donante.getDatosDeEntidadRepresentada() != null) {
      nombre = donante.getDatosDeEntidadRepresentada().getRazonSocial();
      tipo = "JURIDICA";
    } else {
      nombre = "Sin nombre";
      tipo = "DESCONOCIDO";
    }

    return new DonanteResponse(
        donante.getId(),
        nombre,
        donante.getContactos(),
        tipo
    );
  }

  //Get de un donante especifico
  @Override
  public DonanteResponse buscarPorId(Long id){
    Donante donante = this.obtenerDonante(id);
    return this.mapear(donante);
  }

  public Donante obtenerDonante(Long id){
    return donanteRepository.findById(id);
  }

  //Post del nuevo donante
  @Override
  public DonanteResponse agregarDonante(DonanteCreateRequest donanteCreateRequest){
    //TODO
    //this.validarCampos(donanteCreateRequest)
    //Donante donante = new Donante(donanteCreateRequest)
    //this.donanteRepository.save(donante);
    return null;
  }


  //Delete de un donante
  @Override
  public void eliminarDonante(Long id){
    this.donanteRepository.deleteById(id);
  }



}

