package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.AdministradorRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.*;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.PeriodoDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.sugerenciaMatch.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.donaciones.main.events.NotificarUsuarioEventPublisher;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDto;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDtoSalida;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.MensajeDonanteDto;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.impl.CompatibilidadSemantica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.impl.PrioridadSubAtendidos;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.EstadoDeBienNoPerecedero;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.SegmentadorDeFormularioDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.matcheadorDonaciones.MatcheadorDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.matcheadorDonaciones.MatcheoSugerido;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Periodo;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Foto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SugerenciaMatchRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CambiarEstadoRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DonacionServiceImpl implements DonacionService {
  private final DonacionRepository donacionRepository;
  // no es correcto teóricamente que un service se comunique con el repository
  // de otro, debe comunicarse con el service
  private final DonanteRepository donanteRepository;
  private final DonanteService donanteService;
  // no es correcto teóricamente que un service se comunique con el repository
  // de otro, debe comunicarse con el service
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private final SugerenciaMatchRepository sugerenciaMatchRepository;
  private final IncentivosClient incentivosClient;
  private final NotificacionClient notificacionClient;
  private final LogisticaClient logisticaClient;
  private final NotificarUsuarioEventPublisher notificarUsuarioEventPublisher;

  public DonacionServiceImpl(DonanteRepository donanteRepository, DonacionRepository donacionRepository, DonanteService donanteService, EntidadBeneficiariaRepository entidadBeneficiariaRepository, EntidadBeneficiariaService entidadBeneficiariaService, SugerenciaMatchRepository sugerenciaMatchRepository, IncentivosClient incentivosClient, NotificacionClient notificacionClient, LogisticaClient logisticaClient, NotificarUsuarioEventPublisher notificarUsuarioEventPublisher) {
    this.donanteRepository = donanteRepository;
    this.donacionRepository = donacionRepository;
    this.donanteService = donanteService;
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.entidadBeneficiariaService = entidadBeneficiariaService;
    this.sugerenciaMatchRepository = sugerenciaMatchRepository;
    this.incentivosClient = incentivosClient;
    this.notificacionClient = notificacionClient;
    this.logisticaClient = logisticaClient;
    this.notificarUsuarioEventPublisher = notificarUsuarioEventPublisher;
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
        fechaUltimaActualizacion,
        donacion.getSubcategoria(),
        donacion.getNecesidad().getId(),
        donacion.getPeriodo().getId()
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
      Long idDonacion = this.donacionRepository.guardar(donacion);

      // Se agrega la entidad beneficiaria en null, porque todavía no se asignó la donación
      String subcategoriaNombre = donacion.getSubcategoria() != null ? donacion.getSubcategoria().getNombre() : "Sin subcategoría";
      String categoriaNombre = (donacion.getSubcategoria() != null && donacion.getSubcategoria().getCategoria() != null)
              ? donacion.getSubcategoria().getCategoria().getNombre()
              : "Sin categoría";

      this.incentivosClient.agregarDonacion(
              idDonacion,
              request.idDonante(),
              donacion.getCantidad(),
              subcategoriaNombre,
              categoriaNombre,
              donacion.getFechaDeCreacion(),
              null
              );
    });

    return donaciones.stream()
        .map(this::mapearDonacionResponse)
        .collect(Collectors.toList());
  }

  @Override
  public DonacionResponse actualizarEstado(Long id, CambiarEstadoRequest request) {
    Donacion donacion = donacionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación con ID: " + id));

    TipoDeEstado nuevoTipo = TipoDeEstado.valueOf(request.nuevoEstado().toUpperCase());

    if(!donacion.puedeCambiarDeEstado(nuevoTipo)){
      throw new BusinessException("Transición inválida: de " + donacion.getUltimoEstado() + " a " + nuevoTipo);
    }

    EstadoDeUnaDonacion nuevoEstado = new EstadoDeUnaDonacion(
        nuevoTipo,
        request.fechaNuevoEstado() != null ? request.fechaNuevoEstado() : LocalDate.now(),
        request.motivo(),
        request.autorDelCambio()
    );

    donacion.agregarEstado(nuevoEstado);

    if (nuevoTipo == TipoDeEstado.ENTREGA_FALLIDA) {
      donacion.desasignar();
      this.entidadBeneficiariaRepository.guardar(donacion.getNecesidad().getEntidadBeneficiaria());
    }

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

      Categoria cat = new Categoria();
      cat.setNombre("General");
      sub.setCategoria(cat);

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
    this.donacionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación con ID: " + id));
    this.donacionRepository.eliminarDonacion(id);
  }
/*
  @Override
  public List<SugerenciaMatchResponse> sugerenciaDeMatcheoDeDonacion(){
    return this.sugerenciaMatchRepository.findAll().stream()
        .map(this::mapearSugerenciaResponse)
        .collect(Collectors.toList());
  }


  public void realizarMatcheoDonaciones(){
    List<EntidadBeneficiaria> todasLasEntidades = entidadBeneficiariaRepository.findAll();

    MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(
        new CompatibilidadSemantica(),
        new PrioridadSubAtendidos()
    ));

    this.donacionRepository.findAll().stream()
        .filter(donacion -> donacion.getEstadosDeDonaciones().getLast().getTipo() == TipoDeEstado.DEPOSITO)
        .forEach(donacion -> {
          MatcheoSugerido sugerencia = matcheador.seleccionarEntidad(donacion, todasLasEntidades);
          sugerenciaMatchRepository.guardar(sugerencia);
        });
  }

  private SugerenciaMatchResponse mapearSugerenciaResponse(MatcheoSugerido sugerencia) {
    return new SugerenciaMatchResponse(
        sugerencia.getId(),
        sugerencia.getIdDonacion(),
        this.mapeoEntidades(sugerencia.getEntidadesSugeridas()),
        sugerencia.getYaFueSeleccionadoPorElAdministrador()
    );
  }

  private List<EntidadResponseMatcheador> mapeoEntidades(List<EntidadBeneficiaria> entidadesSugeridas) {
    return entidadesSugeridas.stream().map(entidadBeneficiaria -> {
      return new EntidadResponseMatcheador(
        entidadBeneficiaria.getId(),
        entidadBeneficiaria.getRazonSocial(),
        entidadBeneficiaria.getTipo().getTipoEntidad()
      );
    }).collect(Collectors.toList());
  }

  @Override
  public void seleccionarEntidad(Long idMatcheo,Long idEntidadRecibidora){
    EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findById(idEntidadRecibidora).orElseThrow(() -> new ResourceNotFoundException("No se encontró la entidad con ID: " + idEntidadRecibidora));
    MatcheoSugerido matcheoSugerido = sugerenciaMatchRepository.findById(idMatcheo) .orElseThrow(() -> new ResourceNotFoundException("No se encontró el matcheo con ID: " + idMatcheo));
    Donacion donacion = donacionRepository.findById(matcheoSugerido.getIdDonacion()).orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación con ID: " + matcheoSugerido.getIdDonacion()));

    matcheoSugerido.setYaFueSeleccionadoPorElAdministrador(true);
    sugerenciaMatchRepository.guardar(matcheoSugerido);

    entidadBeneficiaria.agregarDonacion(donacion);
    donacion.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.ASIGNACION_REALIZADA,LocalDate.now(),""));
    entidadBeneficiariaRepository.guardar(entidadBeneficiaria);
    donacionRepository.guardar(donacion);
  }
*/
@Override
public List<SugerenciaMatchResponse> sugerenciaDeMatcheoDeDonacion(){
  return this.sugerenciaMatchRepository.findAll().stream()
          .map(this::mapearSugerenciaResponse)
          .collect(Collectors.toList());
}
  private SugerenciaMatchResponse mapearSugerenciaResponse(MatcheoSugerido sugerencia) {
    return new SugerenciaMatchResponse(
            sugerencia.getId(),
            sugerencia.getIdDonacion(),
            this.mapeoNecesidades(sugerencia.getNecesidadesSugeridas()),
            sugerencia.getYaFueSeleccionadoPorElAdministrador()
    );
  }
  private List<NecesidadDto> mapeoNecesidades(List<Necesidad> necesidadesSugeridas) {
    return necesidadesSugeridas.stream().map(necesidad -> {
      return new NecesidadDto(
              necesidad.getId(),
              necesidad.getSubcategoria() != null ? necesidad.getSubcategoria().getNombre() : "Sin subcategoría",
              necesidad.getTipoDeNecesidad() != null ? necesidad.getTipoDeNecesidad().toString() : null,
              necesidad.getCantidad(),
              necesidad.getCantidadDonada(),
              necesidad.getPeriodoCorrespondiente(),
              necesidad.getInicioRecurrencia(),
              this.mapearPeriodos(necesidad.getHistorialPeriodos())
      );
    }).collect(Collectors.toList());
  }
  private List<PeriodoDto> mapearPeriodos(List<Periodo> periodos){
    return periodos.stream().map(periodo ->
        new PeriodoDto(periodo.getId(),
            periodo.getFechaInicio(),
            periodo.getFechaFin(),
            periodo.getCantidadDonada())).toList();
  }
public void realizarMatcheoDonaciones(){
  List<Necesidad> todasLasNecesidades = entidadBeneficiariaRepository.findAllNecesidades();

  MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(
          new CompatibilidadSemantica(),
          new PrioridadSubAtendidos()
  ));
  this.donacionRepository.findAll().stream()
          .filter(donacion -> donacion.getEstadosDeDonaciones().getLast().getTipo() == TipoDeEstado.DEPOSITO)
          .forEach(donacion -> {
            MatcheoSugerido sugerencia = matcheador.seleccionarNecesidad(donacion, todasLasNecesidades);
            sugerenciaMatchRepository.guardar(sugerencia);
          });
}
  @Override
  public void seleccionarNecesidad(Long idMatcheo,Long idNecesidadRecibidora, AdministradorRequest request){
    Necesidad necesidad = entidadBeneficiariaRepository.findNecesidadById(idNecesidadRecibidora).orElseThrow(() -> new ResourceNotFoundException("No se encontró la necesidad con ID: " + idNecesidadRecibidora));
    MatcheoSugerido matcheoSugerido = sugerenciaMatchRepository.findById(idMatcheo) .orElseThrow(() -> new ResourceNotFoundException("No se encontró el matcheo con ID: " + idMatcheo));
    Donacion donacion = donacionRepository.findById(matcheoSugerido.getIdDonacion()).orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación con ID: " + matcheoSugerido.getIdDonacion()));


    matcheoSugerido.setYaFueSeleccionadoPorElAdministrador(true);
    sugerenciaMatchRepository.guardar(matcheoSugerido);


    if(!donacion.puedeCambiarDeEstado(TipoDeEstado.ASIGNACION_REALIZADA)){
      throw new BusinessException("Transición inválida: de " + donacion.getUltimoEstado() + " a " + TipoDeEstado.ASIGNACION_REALIZADA);
    }

    donacion.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.ASIGNACION_REALIZADA,LocalDate.now(),"Asignacion de Donacion", request.autorDelCambio()));
    donacion.asignarNecesidad(necesidad);

    entidadBeneficiariaRepository.guardar(necesidad.getEntidadBeneficiaria());

    donacionRepository.guardar(donacion);
    

    try {
        incentivosClient.actualizarDonacion(donacion.getId(), necesidad.getEntidadBeneficiaria().getRazonSocial());
    } catch (Exception e) {
        java.util.logging.Logger.getLogger(DonacionServiceImpl.class.getName()).warning("Error al actualizar incentivos: " + e.getMessage());
    }

    try {
        logisticaClient.donacionAsignada(
                donacion.getId(),
                donacion.getIdDonante(),
                donacion.getSubcategoria().getNombre(),
                donacion.getCantidad(),
                donacion.fechaMasProximaDeVencimiento(),
                necesidad.getEntidadBeneficiaria().getRazonSocial(),
                necesidad.getEntidadBeneficiaria().getId(),
                necesidad.getEntidadBeneficiaria().getDireccion().getCalle(),
                necesidad.getEntidadBeneficiaria().getDireccion().getLatitud(),
                necesidad.getEntidadBeneficiaria().getDireccion().getLongitud()
        );
    } catch (Exception e) {
        Logger.getLogger(DonacionServiceImpl.class.getName()).warning("Error al notificar a logística: " + e.getMessage());
    }

    // Notificaciones de asignación (Casos 2 y 3)
    try {
        //TODO IMPLEMENTAR CON BROKER
        // Mapear contactos de la entidad
        List<MedioDeContactoDto> contactosEntidad = new ArrayList<>();
        if (necesidad.getEntidadBeneficiaria().getContactos() != null) {
            contactosEntidad = necesidad.getEntidadBeneficiaria().getContactos().stream()
                .map(contacto -> new MedioDeContactoDto(contacto.getValorDelContacto(), contacto.getTipoDeContacto().name()))
                .collect(Collectors.toList());
        }

        // Notificar a la entidad beneficiaria
        if (!contactosEntidad.isEmpty()) {
            notificacionClient.notificarAsignacionEntidad(necesidad.getEntidadBeneficiaria().getRazonSocial(), contactosEntidad, donacion.getDescripcionGeneral());
        }

      //TODO IMPPLEMENTAR CON BROKER
        // Notificar al donante
        donanteRepository.findById(donacion.getIdDonante()).ifPresent(donante -> {
            String nombreDonante = obtenerNombreDonante(donante);
            if (donante.getContactos() != null) {
                List<MedioDeContactoDto> contactosDonante = donante.getContactos().stream()
                    .map(contacto -> new MedioDeContactoDto(contacto.getValorDelContacto(), contacto.getTipoDeContacto().name()))
                    .collect(Collectors.toList());

                if (!contactosDonante.isEmpty()) {
                    notificacionClient.notificarAsignacionDonante(nombreDonante, contactosDonante, donacion.getDescripcionGeneral(), necesidad.getEntidadBeneficiaria().getRazonSocial());
                }
            }
        });
    } catch (Exception e) {
        Logger.getLogger(DonacionServiceImpl.class.getName()).warning("Error al enviar notificaciones de asignación: " + e.getMessage());
    }
  }

  @Override
  public void notificarDonanteEntidadBeneficiaria(List<InicioRutaEventDtoSalida> eventoInicioDeRuta) {
    for (InicioRutaEventDtoSalida dto : eventoInicioDeRuta) {
      notificarUsuarioEventPublisher.publicarNotificacion(dto.medioDeContacto(), dto.mensaje());
    }
  }

  private String obtenerNombreDonante(Donante donante) {
    if (donante.getDatosDePersonaHumana() != null) {
        return donante.getDatosDePersonaHumana().getNombre() + " " + donante.getDatosDePersonaHumana().getApellido();
    } else if (donante.getDatosDeEntidadRepresentada() != null) {
        return donante.getDatosDeEntidadRepresentada().getRazonSocial();
    }
    return "Donante";
  }

  @Override
  public MedioDeContacto recuperarMedioContactoDonante(Long id) {
    Donante donante = donanteService.obtenerDonante(id);
    return donante.getContactos().stream().filter(MedioDeContacto::getEsPreferido).toList().getFirst();
  }

  @Override
  public MedioDeContacto recuperarMedioContactoEntidadBeneficiaria(String razonSocial) {
    EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.findByRazonSocial(razonSocial);
    return entidadBeneficiaria.getContactos().stream().filter(MedioDeContacto::getEsPreferido).toList().getFirst();
  }
}

