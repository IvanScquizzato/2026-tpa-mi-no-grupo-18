package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionAsignadaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeDonacionRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Ciudad;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Pais;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Provincia;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.RecepcionDonacionService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RecepcionDonacionServiceImpl implements RecepcionDonacionService {
  private final DonacionRepository donacionRepository;
  private final EntidadBeneficiariaRepository entidadRepository;
  private final EntregaRepository entregaRepository;
  private final RutaRepository rutaRepository;

  public RecepcionDonacionServiceImpl(DonacionRepository donacionRepository,
                                      EntidadBeneficiariaRepository entidadRepository,
                                      EntregaRepository entregaRepository,
                                      RutaRepository rutaRepository) {
    this.donacionRepository = donacionRepository;
    this.entidadRepository = entidadRepository;
    this.entregaRepository = entregaRepository;
    this.rutaRepository = rutaRepository;
  }

  @Override
  public void procesarAsignacion(DonacionAsignadaRequest request) {
    // 1. Aseguramos que la entidad exista
    EntidadBeneficiaria entidad = entidadRepository.findByIdEntidadDonacionesService(request.getEntidadId())
        .or(() -> entidadRepository.findById(request.getEntidadId()))
        .orElseGet(() -> {
          log.debug("[Flujo 4] Entidad beneficiaria entidadId={} ('{}') no existía en logistica-service; creando réplica local.",
              request.getEntidadId(), request.getRazonSocialEntidad());
          EntidadBeneficiaria nueva = new EntidadBeneficiaria();
          nueva.setId(request.getEntidadId());
          nueva.setIdUsuario(request.getEntidadIdUsuario());
          nueva.setIdEntidadDonacionesService(request.getEntidadId());
          nueva.setRazonSocial(request.getRazonSocialEntidad());
          Double lat = request.getLatitudDestino() != null ? request.getLatitudDestino() : -34.6175;
          Double lon = request.getLongitudDestino() != null ? request.getLongitudDestino() : -58.3675;
          nueva.setDireccion(new Direccion(request.getDireccionEntidad(), 0, new Ciudad("CABA", new Provincia("CABA", new Pais("Argentina", "AR"))), lat, lon));
          return nueva;
        });

    if (request.getEntidadIdUsuario() != null) {
      entidad.setIdUsuario(request.getEntidadIdUsuario());
    }
    if (request.getEntidadId() != null && entidad.getIdEntidadDonacionesService() == null) {
      entidad.setIdEntidadDonacionesService(request.getEntidadId());
    }

    // 2. Upsert por donacionId: si ya existe, solo completamos los datos de la asignación
    Donacion donacion = donacionRepository.findById(request.getDonacionId()).orElse(null);
    if (donacion == null) {
      donacion = new Donacion();
      donacion.setId(request.getDonacionId());
      donacion.setEstado(TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);
    } else if (donacion.getEstado() == null) {
      donacion.setEstado(TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);
    }
    donacion.setDonanteId(request.getDonanteId());
    donacion.setSubcategoria(request.getSubcategoria());
    donacion.setCantidad(request.getCantidad());
    donacion.setFechaVencimiento(request.getFechaVencimiento());
    donacion.setEntidadId(request.getEntidadId());
    donacionRepository.guardar(donacion);

    entidad.removerDonacionAsignada(donacion.getId());
    entidad.agregarDonacionAsignada(donacion);
    entidadRepository.guardar(entidad);

        /*
        // 3. Creamos la Entrega (PENDIENTE)
        Entrega entrega = new Entrega();
        entrega.setDireccionEntidad(request.getDireccionEntidad());
        entrega.setRazonSocialEntidadBeneficiaria(request.getRazonSocialEntidad());
        entrega.setLatitud(request.getLatitudDestino());
        entrega.setLongitud(request.getLongitudDestino());
        entrega.setFueRecibidoPorLaEntidad(false);
        entrega.agregarDonacion(donacion);
        entrega.agregarEstado(new EstadoEntrega("Entrega creada por asignación de donación", AppClock.now().toLocalDate(), TipoDeEstadoEntrega.PENDIENTE));

        Long idEntrega = entregaRepository.guardar(entrega);

        // --- MOCK DE PRUEBA (DESCOMENTAR PARA TESTEAR FLUJO COMPLETO SIN PLANIFICADOR) ---
        Ruta rutaFicticia = new Ruta();
        rutaFicticia.setId(999L);
        rutaFicticia.setDistanciaARecorrer(10.0);
        rutaFicticia.setFechaDeComienzoDeViaje(LocalDateTime.now().plusHours(1));
        rutaFicticia.setFechaFinDeViaje(LocalDateTime.now().plusHours(3));
        rutaFicticia.agregarEstado(new EstadoDeLaRuta(AppClock.now().toLocalDate(), TipoDeEstadoRuta.RUTA_ASIGNADA));

        Parada paradaUnica = new Parada();
        paradaUnica.setNumeroDeParada(1);
        paradaUnica.setFechaEntrega(LocalDateTime.now().plusHours(2));
        paradaUnica.setEntrega(entrega);
        rutaFicticia.agregarParada(paradaUnica);

        rutaRepository.guardar(rutaFicticia);
        System.out.println("MOCK ACTIVADO: Se creó automáticamente la Ruta 999");

        */
    log.info("[Flujo 4] Donación idDonacion={} registrada en logistica-service en estado {} para entidad '{}' (entidadId={}).",
        donacion.getId(), donacion.getEstado(), entidad.getRazonSocial(), entidad.getId());
  }

  @Override
  public DonacionResponse cargarPesaje(PesajeDonacionRequest request, Long id){
    Donacion donacion = donacionRepository.findById(id).orElseGet(() -> {
      log.warn("[Flujo 5] Donación id={} no encontrada previamente en logistica-service al cargar pesaje; creando registro local.", id);
      Donacion nueva = new Donacion();
      nueva.setId(id);
      nueva.setEstado(TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);
      return nueva;
    });

    donacion.setPesoKg(request.peso());
    donacion.setVolumen(request.volumen());
    if (donacion.getEstado() == null || donacion.getEstado() == TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE) {
      donacion.setEstado(TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
    }
    donacionRepository.guardar(donacion);
    log.info("[Flujo 5] Pesaje persistido para donacionId={}: peso={} kg, volumen={} m³, estadoActual={}.",
        id, donacion.getPesoKg(), donacion.getVolumen(), donacion.getEstado());

    return this.donacionResponse(donacion);
  }

  @Override
  public PesajeResponse getPesaje(Long idDonacion) {

    Donacion donacion = donacionRepository.findById(idDonacion).orElseThrow(()-> new ResourceNotFoundException("No se encontro la donación."));
    if(donacion.requierePesaje()){
      throw new ResourceNotFoundException("La donación no fue pesada");
    }
    return new PesajeResponse(donacion.getPesoKg(),donacion.getVolumen(), donacion.getId());
  }

  @Override
  public List<PesajeResponse> getPesajes(List<Long> idDonaciones) {
    List<Donacion> donaciones = donacionRepository.findAllById(idDonaciones);
    return donaciones.stream().filter(d-> !d.requierePesaje())
        .map(d->new PesajeResponse(d.getPesoKg(), d.getVolumen(), d.getId())).toList();
  }

  private DonacionResponse donacionResponse(Donacion donacion) {
    return new DonacionResponse(donacion.getId(), donacion.getSubcategoria(), donacion.getPesoKg(), donacion.getVolumen());
  }
}
