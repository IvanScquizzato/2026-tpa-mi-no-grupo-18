package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.representante.RepresentanteDTO;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.*;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.*;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DonanteServiceImpl implements DonanteService {

  private final DonanteRepository donanteRepository;
  private final DonacionRepository donacionRepository;
  private final NotificacionClient notificacionClient;
  private final IncentivosClient incentivosClient;

  public DonanteServiceImpl(DonanteRepository donanteRepository, DonacionRepository donacionRepository, NotificacionClient notificacionClient, IncentivosClient incentivosClient) {
    this.donanteRepository = donanteRepository;
    this.donacionRepository = donacionRepository;
    this.notificacionClient = notificacionClient;
    this.incentivosClient = incentivosClient;
  }

  //----------------------------------------------Get de todos los donantes-------------------------------------------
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
  //----------------------------------------------Get de todos los donantes-------------------------------------------

  //----------------------------------------------------------------------------Get de un donante especifico---------------------------------------
  // El mapeo del donante a response se debe hacer en el controller, no el service
  @Override
  public DonanteResponse buscarPorId(Long id){
    Donante donante = this.obtenerDonante(id);
    return this.mapear(donante);
  }

  public Donante obtenerDonante(Long id){
    return donanteRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + id));
  }

  @Override
  public DonanteResponse buscarPorIdUsuarioAuth(Long idUsuarioAuth) {
    Donante donante = donanteRepository.findByIdUsuarioAuth(idUsuarioAuth)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante para el usuario de autenticación con id " + idUsuarioAuth));
    return this.mapear(donante);
  }

  @Override
  public Boolean validarUsuarioDeDonante(Long idDonante, Long idUsuarioAuth) {
    Donante donante = donanteRepository.findById(idDonante).orElseThrow(()->  new ResourceNotFoundException( "No existe donante con ese id"));
    return Objects.equals(donante.getIdUsuarioAuth(), idUsuarioAuth);
  }

  @Override
  public Boolean validarDonacionRequestDeDonante(CrearDonacionRequest donacionRequest, Long idUsuarioAuth) {
    Donante donante = donanteRepository.findById(donacionRequest.idDonante()).orElseThrow(() -> new ResourceNotFoundException("El donante no existe"));
    return Objects.equals(donante.getIdUsuarioAuth(), idUsuarioAuth);
  }
  //----------------------------------------------------------------------------Get de un donante especifico---------------------------------------

  //---------------------------------------Post del nuevo donante-------------------------------------------------------
  @Override
  @Transactional
  public DonanteResponse agregarDonante(DonanteCreateRequest request){
    Donante donante = new Donante();

    if (request instanceof HumanoCreateRequest humanoReq) {
      Humana humana = this.crearHumano(humanoReq);
      donante.setDatosDePersonaHumana(humana);
      donante.setTipoPersona(TipoPersona.HUMANA);
      donante.setIdUsuarioAuth(humanoReq.idUsuarioAuth());
      this.agregarContactos(donante, humanoReq.contactos());
    } else if (request instanceof JuridicoCreateRequest juridicoReq) {
      Juridica juridica = this.crearJuridica(juridicoReq);
      donante.setDatosDeEntidadRepresentada(juridica);
      donante.setTipoPersona(TipoPersona.JURIDICA);
      this.agregarContactos(donante, juridicoReq.contactos());
    }
    this.donanteRepository.save(donante);
    DonanteResponse donanteResponse = this.mapear(donante);
    this.incentivosClient.agregarDonante(donanteResponse);
    return donanteResponse;
  }

  private Juridica crearJuridica(JuridicoCreateRequest juridicaRequest){
    Juridica juridica = new Juridica();
    juridica.setRazonSocial(juridicaRequest.razonSocial());
    juridica.setRubro(juridicaRequest.rubro());
    if (juridicaRequest.tipoJuridica() != null) {
      TipoPersonaJuridica tipo = new TipoPersonaJuridica();
      tipo.setTipo(juridicaRequest.tipoJuridica());
      juridica.setTipoJuridica(tipo);
    }
    this.agregarRepresentantes(juridica, juridicaRequest.representantes());
    return juridica;
  }

  private Humana crearHumano(HumanoCreateRequest humanoRequest){
    Humana humana = new Humana();
    humana.setNombre(humanoRequest.nombre());
    humana.setApellido(humanoRequest.apellido());
    humana.setNumeroDeDocumento(humanoRequest.numeroDeDocumento());
    humana.setGenero(humanoRequest.genero());
    if (humanoRequest.fechaDeNacimiento() != null) {
      humana.setFechaDeNacimiento(humanoRequest.fechaDeNacimiento());
    }
    if (humanoRequest.calle() != null || humanoRequest.altura() != null) {
      Direccion direccion = new Direccion();
      direccion.setCalle(humanoRequest.calle());
      direccion.setAltura(humanoRequest.altura());
      humana.setDireccion(direccion);
    }
    return humana;
  }

  private void agregarContactos(Donante donante, List<MedioDeContactoDTO> contactosDTO) {
    if (contactosDTO != null) {
      contactosDTO.forEach(dto -> {
        boolean preferido = Boolean.TRUE.equals(dto.esPreferido());
        MedioDeContacto medio = new MedioDeContacto(dto.tipo(), dto.valor(), preferido);
        donante.agregarContacto(medio);
      });
    }
  }

  private void agregarRepresentantes(Juridica juridica, List<RepresentanteDTO> representantesDTO) {
    if (representantesDTO != null) {
      representantesDTO.forEach(representanteDTO -> {
        MedioDeContacto medio = null;
        if (representanteDTO.contacto() != null) {
          medio = new MedioDeContacto(representanteDTO.contacto().tipo(), representanteDTO.contacto().valor(), true);
        }
        Representante rep = new Representante(representanteDTO.nombre(), medio);
        juridica.agregarRepresentante(rep);
      });
    }
  }
  //---------------------------------------Post del nuevo donante-------------------------------------------------------

  //-----------------------------------------Delete de un donante--------------------------------------------------------
  @Override
  @Transactional
  public void eliminarDonante(Long id){
    this.donanteRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + id));
    this.donanteRepository.deleteById(id);
  }
  //-----------------------------------------Delete de un donante--------------------------------------------------------

  //-----------------------------------------Inactividad de donantes-----------------------------------------------------
  @Override
  public void verificarInactividadDonantes() {
    List<Donante> donantes = donanteRepository.findAll();

    for (Donante donante : donantes) {
      List<Donacion> donacionesDelDonante = donacionRepository.findByIdDonante(donante.getId());

      Optional<Donacion> ultimaDonacion = donacionesDelDonante.stream()
          .max(Comparator.comparing(Donacion::getFechaDeCreacion));

      //TODO BROKER DONANTE INACTIVO
      if (ultimaDonacion.isPresent()) {
        long diasInactividad = ChronoUnit.DAYS.between(ultimaDonacion.get().getFechaDeCreacion(), LocalDate.now());
        if (diasInactividad > 20) {
          String nombre = obtenerNombreDonante(donante);
          List<MedioDeContactoDto> contactosMapeados = donante.getContactos().stream()
                  .map(contacto -> new MedioDeContactoDto(contacto.getValorDelContacto(), contacto.getTipoDeContacto().name()))
                  .collect(Collectors.toList());

          notificacionClient.notificarInactividad(nombre, contactosMapeados);
        }
      }
    }
  }

  @Override
  public MedioDeContacto buscarMedioDeContactoPorId(Long usuariosId) {
    Donante donante = this.obtenerDonante(usuariosId);
    return donante.getContactos().stream()
        .filter(MedioDeContacto::getEsPreferido)
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException(
            "El donante con id " + usuariosId + " no tiene un medio de contacto preferido"));
  }

  private String obtenerNombreDonante(Donante donante) {
    if (donante.getDatosDePersonaHumana() != null) {
      return donante.getDatosDePersonaHumana().getNombre() + " " + donante.getDatosDePersonaHumana().getApellido();
    } else if (donante.getDatosDeEntidadRepresentada() != null) {
      return donante.getDatosDeEntidadRepresentada().getRazonSocial();
    }
    return "Donante";
  }
}


