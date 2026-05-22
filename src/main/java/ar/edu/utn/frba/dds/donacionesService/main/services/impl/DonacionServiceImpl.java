package ar.edu.utn.frba.dds.donacionesService.main.services.impl;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.*;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.EstadoDeBienNoPerecedero;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.SegmentadorDeFormularioDonacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donacionesService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donacionesService.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Foto;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonacionService;
import org.springframework.stereotype.Service;


import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CambiarEstadoRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonacionServiceImpl implements DonacionService {
  private final DonacionRepository donacionRepository;
  private final DonanteRepository donanteRepository;

  public DonacionServiceImpl(DonanteRepository donanteRepository, DonacionRepository donacionRepository) {
    this.donanteRepository = donanteRepository;
    this.donacionRepository = donacionRepository;
  }

  @Override
  public List<DonacionResponse> obtenerTodas(){
    return donacionRepository.findAll().stream().map(this::mapearDonacionResponse).collect(Collectors.toList());
  }

  public DonacionResponse mapearDonacionResponse(Donacion donacion){
    List<BienResponse> bienesResponse = this.mapearBienes(donacion.getBienes());
    

    EstadoDeUnaDonacion ultimoEstado = donacion.getEstadosDeDonaciones().getLast();
    TipoDeEstado estadoResponse = ultimoEstado.getTipo();
    LocalDate fechaUltimaActualizacion = ultimoEstado.getFecha();

    return new DonacionResponse(
        donacion.getId(),
        bienesResponse,
        donacion.getDescripcionGeneral(),
        estadoResponse,
        fechaUltimaActualizacion
    );
  }

  private List<BienResponse> mapearBienes(List<Bien> bienes) {
    return bienes.stream().map(bien -> new BienResponse(bien.getNombre(), bien.getCantidad(), bien.getDescripcion())).collect(Collectors.toList());
  }

  @Override
  public List<DonacionResponse> obtenerDonaciones(Long id){
    //Validamos que el donante exista antes de buscar sus donaciones
    this.donanteRepository.findById(id); 
    return donacionRepository.findByIdOwner(id).stream().map(this::mapearDonacionResponse).collect(Collectors.toList());
  }


  @Override
  public List<DonacionResponse> crearDonacion(CrearDonacionRequest request){

    this.donanteRepository.findById(request.idDonante());

    List<Bien> bienes = request.bienes().stream()
        .map(this::mapearBien)
        .collect(Collectors.toList());

    SegmentadorDeFormularioDonacion segmentador = new SegmentadorDeFormularioDonacion();
    List<Donacion> donaciones = segmentador.segmentar(bienes);

    donaciones.forEach(donacion -> {
      donacion.setIdDonante(request.idDonante());
      donacion.setDescripcionGeneral(request.descripcionGeneral());
      this.donacionRepository.guardar(donacion);
    });

    return donaciones.stream()
        .map(this::mapearDonacionResponse)
        .collect(Collectors.toList());
  }

  @Override
  public DonacionResponse actualizarEstado(Long id, CambiarEstadoRequest request) {
    Donacion donacion = donacionRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("No se encontró la donación con ID: " + id));

    TipoDeEstado nuevoTipo = TipoDeEstado.valueOf(request.nuevoEstado().toUpperCase());
    
    EstadoDeUnaDonacion nuevoEstado = new EstadoDeUnaDonacion(
        nuevoTipo,
        request.fechaNuevoEstado() != null ? request.fechaNuevoEstado() : LocalDate.now(),
        request.motivo()
    );

    donacion.agregarEstado(nuevoEstado);
    this.donacionRepository.guardar(donacion);

    return this.mapearDonacionResponse(donacion);
  }

  private Bien mapearBien(BienRequest request){
    Bien bien = new Bien();
    bien.setNombre(request.nombre());
    bien.setDescripcion(request.descripcion());
    bien.setCantidad(request.cantidad());
    bien.setUnidadDeMedida(request.unidadDeMedida());

    //Subcategoria
    if (request.subcategoria() != null) {
      Subcategoria sub = new Subcategoria();
      sub.setNombre(request.subcategoria());
      bien.setSubcategoria(sub);
    }

    //Foto
    if (request.urlFoto() != null) {
      bien.setFoto(new Foto(request.urlFoto(), "Foto de " + request.nombre()));
    }

    // Estado
    if (request.estado() != null) {
      if (request.estado().equalsIgnoreCase("NUEVO")) {
        bien.setEstado(EstadoDeBienNoPerecedero.NUEVO);
      } else {
        bien.setEstado(EstadoDeBienNoPerecedero.USADO);
      }
    }

    // Vencimiento
    if (request.fechaVencimiento() != null) {
      bien.setFechaVencimiento(request.fechaVencimiento());
    }

    return bien;
  }

  @Override
  public void eliminarDonacion(Long id){
    this.donacionRepository.eliminarDonacion(id);
  }



}

