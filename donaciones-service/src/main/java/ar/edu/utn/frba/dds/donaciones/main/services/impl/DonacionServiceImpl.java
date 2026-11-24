package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.donaciones.main.dtos.AdministradorRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CasoExitoResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionFiltro;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.EntidadesAyudadasResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.PeriodoDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.sugerenciaMatch.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDtoSalida;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.impl.CompatibilidadSemantica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.impl.PrioridadSubAtendidos;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.EstadoDeBienNoPerecedero;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Foto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.SegmentadorDeFormularioDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Juridica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.matcheadorDonaciones.MatcheadorDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.matcheadorDonaciones.MatcheoSugerido;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Periodo;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionSpecs;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SugerenciaMatchRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.donaciones.main.services.SubcategoriaService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteService donanteService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final SubcategoriaService subcategoriaService;
    private final SugerenciaMatchRepository sugerenciaMatchRepository;
    private final IncentivosClient incentivosClient;
    private final NotificacionClient notificacionClient;
    private final LogisticaClient logisticaClient;
    private final Clock clock;

    public DonacionServiceImpl(DonacionRepository donacionRepository, DonanteService donanteService, EntidadBeneficiariaService entidadBeneficiariaService, SubcategoriaService subcategoriaService, SugerenciaMatchRepository sugerenciaMatchRepository, IncentivosClient incentivosClient, NotificacionClient notificacionClient, LogisticaClient logisticaClient, Clock clock) {
        this.donacionRepository = donacionRepository;
        this.donanteService = donanteService;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.subcategoriaService = subcategoriaService;
        this.sugerenciaMatchRepository = sugerenciaMatchRepository;
        this.incentivosClient = incentivosClient;
        this.notificacionClient = notificacionClient;
        this.logisticaClient = logisticaClient;
        this.clock = clock;
    }

    @Override
    public List<DonacionResponse> obtenerTodas() {
        return donacionRepository.findAll().stream().map(this::mapearDonacionResponse).collect(Collectors.toList());
    }

    @Override
    public List<DonacionResponse> obtenerDonacionesFiltradas(DonacionFiltro filtro) {
        DonacionFiltro f = filtro != null ? filtro : new DonacionFiltro(null, null, null, null, null, null, null);
        Specification<Donacion> spec = DonacionSpecs.porDonante(f.idDonante())
                .and(DonacionSpecs.porEstadoActual(f.estado()))
                .and(DonacionSpecs.porCategorias(f.categoriaIds()))
                .and(DonacionSpecs.porSubcategorias(f.subcategoriaIds()))
                .and(DonacionSpecs.porNecesidad(f.idNecesidad()))
                .and(DonacionSpecs.porRangoDeFecha(parsearFecha(f.fechaDesde(), "fechaDesde"), parsearFecha(f.fechaHasta(), "fechaHasta")));
        return donacionRepository.findAll(spec).stream().map(this::mapearDonacionResponse).collect(Collectors.toList());
    }

    private LocalDate parsearFecha(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new BusinessException("El campo " + campo + " debe tener formato yyyy-MM-dd");
        }
    }

    @Override
    public List<DonacionResponse> obtenerPorIdNecesidad(Long idNecesidad) {
        List<DonacionResponse> donaciones = donacionRepository.findAll().stream()
                .filter(d -> d.getNecesidad() != null && idNecesidad.equals(d.getNecesidad().getId()))
                .map(this::mapearDonacionResponse).collect(Collectors.toList());
        long entregadas = donaciones.stream().filter(d -> d.estado() == TipoDeEstado.ENTREGADA).count();
        log.debug("[Flujo 7] Donaciones asociadas a necesidadId={}: total={}, entregadas={}.",
                idNecesidad, donaciones.size(), entregadas);
        return donaciones;
    }

    public DonacionResponse mapearDonacionResponse(Donacion donacion) {
        List<BienResponse> bienesResponse = this.mapearBienes(donacion.getBienes());

        EstadoDeUnaDonacion ultimoEstado = donacion.getEstadosDeDonaciones().getLast();
        TipoDeEstado estadoResponse = ultimoEstado.getTipo();
        LocalDate fechaUltimaActualizacion = ultimoEstado.getFecha();
        return new DonacionResponse(
                donacion.getId(),
                bienesResponse,
                bienesResponse.stream().mapToDouble(BienResponse::cantidad).sum(),
                donacion.getDescripcionGeneral(),
                estadoResponse,
                fechaUltimaActualizacion,
                mapearSubcategoria(donacion.getSubcategoria()),
                donacion.getNecesidad() != null ? donacion.getNecesidad().getId() : null,
                donacion.getPeriodo() != null ? donacion.getPeriodo().getId() : null,
                donacion.getFotoEntrega(),
                donacion.getNecesidad() != null? donacion.getNecesidad().getEntidadBeneficiaria().getRazonSocial(): null
        );
    }

    private List<BienResponse> mapearBienes(List<Bien> bienes) {
        return bienes.stream()
            .map(bien -> new BienResponse(
                bien.getNombre(),
                bien.getCantidad(),
                bien.getDescripcion(),
                bien.getFoto() != null ? bien.getFoto().getUrlFoto() : null
            ))
            .collect(Collectors.toList());
    }

    private SubcategoriaResponse mapearSubcategoria(Subcategoria subcategoria) {
        if (subcategoria == null) {
            return null;
        }

        return new SubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                subcategoria.getCategoria() != null ? subcategoria.getCategoria().getId() : null,
                subcategoria.getCategoria() != null ? subcategoria.getCategoria().getNombre() : null,
                subcategoria.getUnidadDeMedida()
        );
    }

    @Override
    public List<DonacionResponse> obtenerDonaciones(Long id) {
        //Validamos que el donante exista antes de buscar sus donaciones
        this.donanteService.obtenerDonante(id);
        return donacionRepository.findByIdDonante(id).stream().map(this::mapearDonacionResponse).collect(Collectors.toList());
    }

    @Override
    public EntidadesAyudadasResponse contarEntidadesAyudadasEsteMes(Long idDonante) {
        //404 si el donante no existe, igual que obtenerDonaciones
        this.donanteService.obtenerDonante(idDonante);
        YearMonth mesActual = YearMonth.now(clock);
        LocalDate inicio = mesActual.atDay(1);
        LocalDate fin = mesActual.atEndOfMonth();
        long cantidad = donacionRepository.contarEntidadesDistintasAyudadas(idDonante, inicio, fin);
        log.debug("[Flujo 8] Conteo de entidades distintas ayudadas para donanteId={} en {}: cantidad={}.",
                idDonante, mesActual, cantidad);
        return new EntidadesAyudadasResponse(idDonante, mesActual.getYear(), mesActual.getMonthValue(), cantidad);
    }


    @Override
    @Transactional
    public List<DonacionResponse> crearDonacion(CrearDonacionRequest request) {
        int cantidadBienesDeclarados = request.bienes() != null ? request.bienes().size() : 0;
        log.info("[Flujo 3] Recepción de donación en depósito. DonanteId: {}, Bienes declarados: {}, Descripción: '{}'.",
                request.idDonante(), cantidadBienesDeclarados, request.descripcionGeneral());

        this.donanteService.obtenerDonante(request.idDonante());
        log.debug("[Flujo 3] Donante verificado correctamente (donanteId={}). Mapeando y validando {} bienes...",
                request.idDonante(), cantidadBienesDeclarados);

        List<Bien> bienes = request.bienes().stream()
                .map(this::mapearBien)
                .collect(Collectors.toList());

        long conFoto = bienes.stream().filter(b -> b.getFoto() != null).count();
        long conVencimiento = bienes.stream().filter(b -> b.getFechaVencimiento() != null).count();
        log.debug("[Flujo 3] {} bienes mapeados y validados (conFoto={}, conFechaVencimiento={}). Iniciando segmentación automática...",
                bienes.size(), conFoto, conVencimiento);

        SegmentadorDeFormularioDonacion segmentador = new SegmentadorDeFormularioDonacion();
        List<Donacion> donaciones = segmentador.segmentar(bienes);
        log.info("[Flujo 3] Segmentación automática: Lote dividido en {} donaciones independientes en estado EN_DEPOSITO (donanteId={}).",
                donaciones.size(), request.idDonante());

        donaciones.forEach(donacion -> {
            donacion.setIdDonante(request.idDonante());
            donacion.setDescripcionGeneral(request.descripcionGeneral());
            Donacion guardada = this.donacionRepository.save(donacion);

            String subcategoriaNombre = donacion.getSubcategoria() != null ? donacion.getSubcategoria().getNombre() : "Sin subcategoría";
            String categoriaNombre = (donacion.getSubcategoria() != null && donacion.getSubcategoria().getCategoria() != null)
                    ? donacion.getSubcategoria().getCategoria().getNombre()
                    : "Sin categoría";

            log.info("[Flujo 3] Donación persistida en depósito: donacionId={}, donanteId={}, subcategoría='{}', categoría='{}', cantidadTotal={}, bienesEnLote={}, estado={}.",
                    guardada.getId(), request.idDonante(), subcategoriaNombre, categoriaNombre, donacion.getCantidad(),
                    donacion.getBienes() != null ? donacion.getBienes().size() : 0, guardada.getUltimoEstado());

            try {
                log.debug("[Flujo 3] Notificando creación de donacionId={} (donanteId={}) a incentivos-service...",
                        guardada.getId(), request.idDonante());
                this.incentivosClient.agregarDonacion(
                        guardada.getId(),
                        request.idDonante(),
                        donacion.getCantidad(),
                        subcategoriaNombre,
                        categoriaNombre,
                        donacion.getFechaDeCreacion(),
                        null
                );
            } catch (Exception e) {
                log.warn("[Flujo 3] [Flujo Resiliencia] Servicio dependiente incentivos-service no responde al registrar donacionId={}. Ejecutando degradación funcional (fallback): {}",
                        guardada.getId(), e.getMessage());
            }
        });

        return donaciones.stream()
                .map(this::mapearDonacionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DonacionResponse actualizarEstado(Long id, CambiarEstadoRequest request) {
        Donacion donacion = donacionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[Flujo 5] Donación no encontrada al actualizar estado: donacionId={}.", id);
                    return new ResourceNotFoundException("No se encontró la donación con ID: " + id);
                });

        TipoDeEstado nuevoTipo = TipoDeEstado.valueOf(request.nuevoEstado().toUpperCase());
        TipoDeEstado estadoAnterior = donacion.getUltimoEstado();
        String flujoTag = nuevoTipo == TipoDeEstado.ENTREGADA ? "[Flujo 6]"
                : (nuevoTipo == TipoDeEstado.ENTREGA_FALLIDA ? "[Flujo Error 3]" : "[Flujo 5]");

        if (donacion.getUltimoEstado() == nuevoTipo) {
            if (request.fotoEntrega() != null && !request.fotoEntrega().isBlank()) {
                donacion.setFotoEntrega(request.fotoEntrega());
                this.donacionRepository.save(donacion);
            }
            return this.mapearDonacionResponse(donacion);
        }

        if (!donacion.puedeCambiarDeEstado(nuevoTipo)) {
            log.warn("{} Transición de estado inválida para donacionId={}: {} -> {} (autor='{}').",
                    flujoTag, id, estadoAnterior, nuevoTipo, request.autorDelCambio());
            throw new BusinessException("Transición inválida: de " + donacion.getUltimoEstado() + " a " + nuevoTipo);
        }

        EstadoDeUnaDonacion nuevoEstado = new EstadoDeUnaDonacion(
                nuevoTipo,
                request.fechaNuevoEstado() != null ? request.fechaNuevoEstado() : AppClock.now().toLocalDate(),
                request.motivo(),
                request.autorDelCambio()
        );

        donacion.agregarEstado(nuevoEstado);

        if (request.fotoEntrega() != null && !request.fotoEntrega().isBlank()) {
            donacion.setFotoEntrega(request.fotoEntrega());
            log.info("[Flujo 6] Foto de constancia de entrega registrada para donacionId={} (chars={}).",
                    id, request.fotoEntrega().length());
        }

        if (nuevoTipo == TipoDeEstado.ENTREGA_FALLIDA || nuevoTipo == TipoDeEstado.DEPOSITO) {
            if (donacion.getNecesidad() != null) {
                Long necesidadIdAnterior = donacion.getNecesidad().getId();
                EntidadBeneficiaria entidad = donacion.getNecesidad().getEntidadBeneficiaria();
                donacion.desasignar();
                if (entidad != null) {
                    this.entidadBeneficiariaService.guardarEntidad(entidad);
                }
                log.info("[Flujo Error 3] DonacionId={} desasignada de necesidadId={} (entidad='{}') al pasar a estado {} para regreso a depósito y futura replanificación.",
                        id, necesidadIdAnterior, entidad != null ? entidad.getRazonSocial() : "N/A", nuevoTipo);
            } else if (nuevoTipo == TipoDeEstado.ENTREGA_FALLIDA) {
                log.info("[Flujo Error 3] DonacionId={} marcada como ENTREGA_FALLIDA (sin necesidad asignada activa); lista para reingreso al depósito.", id);
            }
        }

        if (nuevoTipo == TipoDeEstado.ENTREGADA) {
            String razonSocial = (donacion.getNecesidad() != null && donacion.getNecesidad().getEntidadBeneficiaria() != null)
                    ? donacion.getNecesidad().getEntidadBeneficiaria().getRazonSocial()
                    : "Entidad Beneficiaria";
            log.info("[Flujo 6] DonacionId={} confirmada como ENTREGADA a '{}': actualizando incentivos-service y despachando notificaciones ENTREGA_EXITO.",
                    donacion.getId(), razonSocial);
            try {
                incentivosClient.actualizarDonacion(donacion.getId(), razonSocial);
            } catch (Exception e) {
                log.warn("[Flujo 6] [Flujo Resiliencia] No se pudo notificar recepción de donacionId={} a incentivos-service (degradación funcional): {}",
                        donacion.getId(), e.getMessage());
            }

            try {
                Donante donante = donanteService.obtenerDonante(donacion.getIdDonante());
                if (donante != null) {
                    List<MedioDeContactoDto> contactosDonante = (donante.getContactos() != null)
                            ? donante.getContactos().stream()
                            .map(c -> new MedioDeContactoDto(c.getValorDelContacto(), c.getTipoDeContacto().name()))
                            .toList()
                            : List.of();
                    log.debug("[Flujo 6] Publicando notificación ENTREGA_EXITO para Donante '{}' (donanteId={}, idUsuarioAuth={}, contactos={}).",
                            obtenerNombreDonante(donante), donacion.getIdDonante(), donante.getIdUsuarioAuth(), contactosDonante.size());
                    notificacionClient.notificarEntregaExitosa(
                            donante.getIdUsuarioAuth(),
                            obtenerTipoDestinatario(donante),
                            obtenerNombreDonante(donante),
                            contactosDonante,
                            donacion.getDescripcionGeneral(),
                            razonSocial,
                            "Camión de Logística",
                            donacion.getId()
                    );
                }

                if (donacion.getNecesidad() != null && donacion.getNecesidad().getEntidadBeneficiaria() != null) {
                    EntidadBeneficiaria ent = donacion.getNecesidad().getEntidadBeneficiaria();
                    List<MedioDeContactoDto> contactosEnt = (ent.getContactos() != null)
                            ? ent.getContactos().stream()
                            .map(c -> new MedioDeContactoDto(c.getValorDelContacto(), c.getTipoDeContacto().name()))
                            .toList()
                            : List.of();
                    log.debug("[Flujo 6] Publicando notificación ENTREGA_EXITO para Entidad '{}' (idUsuarioAuth={}, contactos={}).",
                            razonSocial, ent.getIdUsuarioAuth(), contactosEnt.size());
                    notificacionClient.notificarEntregaExitosa(
                            ent.getIdUsuarioAuth(),
                            "ENTIDAD",
                            razonSocial,
                            contactosEnt,
                            donacion.getDescripcionGeneral(),
                            razonSocial,
                            "Camión de Logística",
                            donacion.getId()
                    );
                }
            } catch (Exception e) {
                log.warn("[Flujo 6] [Flujo Resiliencia] Error al despachar notificaciones de entrega exitosa para donacionId={} (degradación funcional): {}",
                        donacion.getId(), e.getMessage());
            }
        }

        this.donacionRepository.save(donacion);
        log.info("{} Donación #{} cambió de estado: {} -> {} (autor='{}', motivo='{}').",
                flujoTag, id, estadoAnterior, nuevoTipo, request.autorDelCambio(), request.motivo());

        if (nuevoTipo == TipoDeEstado.DEPOSITO) {
            log.info("[Flujo Error 3] DonacionId={} reingresada a DEPOSITO: disparando re-ejecución de matchmaking para futura replanificación.", id);
            this.realizarMatcheoDonaciones();
        }

        return this.mapearDonacionResponse(donacion);
    }

    private Bien mapearBien(BienRequest request) {
        LocalDate hoy = this.clock != null ? LocalDate.now(this.clock) : AppClock.now().toLocalDate();
        if (request.fechaVencimiento() != null && request.fechaVencimiento().isBefore(hoy)) {
            log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien perecedero '{}': fecha vencimiento {} anterior a fecha actual {}.",
                    request.nombre(), request.fechaVencimiento(), hoy);
            throw new BusinessException("El bien '" + request.nombre() + "' tiene fecha de vencimiento "
                    + request.fechaVencimiento() + ", anterior a la fecha actual (" + hoy
                    + "). No se pueden registrar bienes vencidos.");
        }

        Bien bien = new Bien();
        if(request.nombre() == null){
            log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien: nombre ausente.");
            throw new BusinessException("El bien tiene que tener nombre");
        }
        if(request.cantidad() != null){
            if(request.cantidad() <=0){
                log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien '{}': cantidad inválida ({}).", request.nombre(), request.cantidad());
                throw new BusinessException("El bien tiene que tener cantidad");
            }
        }
        else{
            log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien '{}': cantidad nula.", request.nombre());
            throw new BusinessException("El bien tiene que tener cantidad");
        }
        if(request.subcategoriaId() ==null){
            log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien '{}': subcategoriaId ausente.", request.nombre());
            throw new BusinessException("El bien tiene que tener el id de la subcategoria");
        }
        if(request.estado() != null){
            if(!request.estado().equals(EstadoDeBienNoPerecedero.USADO.toString()) && !request.estado().equals(EstadoDeBienNoPerecedero.NUEVO.toString())){
                log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien '{}': estado inválido '{}'.", request.nombre(), request.estado());
                throw new BusinessException("El bien tiene que tener el estado Nuevo o Usado");
            }
        }
        else{
            log.warn("[Flujo 3] [Flujo Error 2] Rechazo de bien '{}': estado ausente.", request.nombre());
            throw new BusinessException("El bien tiene que tener estado Nuevo o Usado");
        }
        if(request.fechaVencimiento() != null && request.fechaVencimiento().isBefore(hoy)){
            throw new BusinessException("El bien tiene que tener fecha de vencimiento en el futuro");
        }
        bien.setNombre(request.nombre());
        bien.setDescripcion(request.descripcion());
        bien.setCantidad(request.cantidad());

        // Subcategoría y Unidad
        if (request.subcategoriaId() != null) {
            Subcategoria sub = this.subcategoriaService.buscarEntidadPorId(request.subcategoriaId());
            bien.setSubcategoria(sub);
            bien.setUnidadDeMedida(sub.getUnidadDeMedida());
        } else if (request.unidadDeMedida() != null) {
            bien.setUnidadDeMedida(request.unidadDeMedida());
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

        log.debug("[Flujo 3] Bien validado y mapeado: nombre='{}', cantidad={}, estado={}, subcategoría='{}', vencimiento={}, conFoto={}.",
                bien.getNombre(), bien.getCantidad(), bien.getEstado(),
                bien.getSubcategoria() != null ? bien.getSubcategoria().getNombre() : "N/A",
                bien.getFechaVencimiento(), bien.getFoto() != null);
        return bien;
    }

    @Override
    @Transactional
    public void eliminarDonacion(Long id) {
        this.donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación con ID: " + id));
        this.donacionRepository.deleteById(id);
    }

    @Override
    public List<SugerenciaMatchResponse> sugerenciaDeMatcheoDeDonacion() {
        List<MatcheoSugerido> sugerencias = this.sugerenciaMatchRepository.findAll();
        long pendientes = sugerencias.stream()
                .filter(s -> !Boolean.TRUE.equals(s.getYaFueSeleccionadoPorElAdministrador()))
                .count();
        log.debug("[Flujo 4] Consultando sugerencias de matchmaking: total={}, pendientesDeSeleccion={}.",
                sugerencias.size(), pendientes);
        return sugerencias.stream()
                .map(this::mapearSugerenciaResponse)
                .collect(Collectors.toList());
    }

    private SugerenciaMatchResponse mapearSugerenciaResponse(MatcheoSugerido sugerencia) {
        return new SugerenciaMatchResponse(
                sugerencia.getId(),
                sugerencia.getDonacion().getId(),
                this.mapeoNecesidades(sugerencia.getDonacion(), sugerencia.getNecesidadesSugeridas()),
                sugerencia.getYaFueSeleccionadoPorElAdministrador()
        );
    }

    // ----------------- MAPEO NECESIDADES (Rama feature) -----------------
    private List<NecesidadDto> mapeoNecesidades(Donacion donacion, List<Necesidad> necesidadesSugeridas) {
        List<Necesidad> ordenSemantica = donacion != null
                ? new CompatibilidadSemantica().aplicarCriterioDeSelecion(donacion, necesidadesSugeridas)
                : necesidadesSugeridas;
        List<Necesidad> ordenPrioridad = donacion != null
                ? new PrioridadSubAtendidos().aplicarCriterioDeSelecion(donacion, necesidadesSugeridas)
                : necesidadesSugeridas;

        log.debug("[Flujo 4] Ranking comparativo armado para donacionId={}: {} necesidades sugeridas evaluadas (Compatibilidad Semántica vs Prioridad Sub-atendidos).",
                donacion != null ? donacion.getId() : null, necesidadesSugeridas != null ? necesidadesSugeridas.size() : 0);

        return necesidadesSugeridas.stream().map(necesidad -> {
            int rankSem = Math.max(1, ordenSemantica.indexOf(necesidad) + 1);
            int rankPrio = Math.max(1, ordenPrioridad.indexOf(necesidad) + 1);
            int cantDonacionesTrimestre = necesidad.getDonacionesUltimoTrimestreDeEntidad() != null
                    ? necesidad.getDonacionesUltimoTrimestreDeEntidad().size()
                    : 0;
            double scoreSem = Math.round((1.0 / rankSem) * 100.0) / 100.0;
            double scorePrio = Math.round((1.0 / (1.0 + 0.1 * cantDonacionesTrimestre)) * 100.0) / 100.0;

            String etiquetaAlgoritmo;
            if (rankSem == 1 && rankPrio == 1) {
                etiquetaAlgoritmo = "Consenso (Ambos Algoritmos)";
            } else if (rankSem < rankPrio) {
                etiquetaAlgoritmo = "Compatibilidad Semántica";
            } else if (rankPrio < rankSem) {
                etiquetaAlgoritmo = "Prioridad Sub-atendidos";
            } else {
                etiquetaAlgoritmo = "Ambos Algoritmos";
            }

            String razonSocial = necesidad.getEntidadBeneficiaria() != null
                    ? necesidad.getEntidadBeneficiaria().getRazonSocial()
                    : "Entidad Beneficiaria";

            return new NecesidadDto(
                    necesidad.getId(),
                    necesidad.getSubcategoria() != null ? this.mapearSubcategoria(necesidad.getSubcategoria()) : null,
                    necesidad.getTipoDeNecesidad() != null ? necesidad.getTipoDeNecesidad().obtenerNombre() : null,
                    necesidad.getCantidad(),
                    necesidad.getCantidadDonada(),
                    necesidad.getPeriodoCorrespondiente(),
                    necesidad.getInicioRecurrencia(),
                    necesidad.getUltimoPeriodo().map(Periodo::getFechaFin).orElse(null),
                    EntidadBeneficiariaImpl.calcularTiempoRestante(necesidad),
                    necesidad.getDonacionesAsignadas().stream().map(this::mapearDonacionResponse).toList(),
                    this.mapearPeriodos(necesidad.getHistorialPeriodos()),
                    razonSocial,
                    necesidad.getDescripcion(),
                    etiquetaAlgoritmo,
                    rankSem,
                    scoreSem,
                    rankPrio,
                    scorePrio,
                    cantDonacionesTrimestre,
                    null
            );
        }).collect(Collectors.toList());
    }
    // ---------------------------------------------------------------------

    private List<PeriodoDto> mapearPeriodos(List<Periodo> periodos) {
        return periodos.stream().map(periodo ->
                new PeriodoDto(periodo.getId(),
                        periodo.getFechaInicio(),
                        periodo.getFechaFin(),
                        periodo.getCantidadDonada())).toList();
    }

    @Transactional
    public void realizarMatcheoDonaciones() {
        long inicioMs = System.currentTimeMillis();
        List<Necesidad> todasLasNecesidades = entidadBeneficiariaService.findAllNecesidades();
        List<MatcheoSugerido> existentes = sugerenciaMatchRepository.findAll();
        List<Donacion> donacionesEnDeposito = this.donacionRepository.findAll().stream()
                .filter(donacion -> donacion.getEstadosDeDonaciones() != null
                        && !donacion.getEstadosDeDonaciones().isEmpty()
                        && donacion.getEstadosDeDonaciones().getLast().getTipo() == TipoDeEstado.DEPOSITO)
                .toList();

        log.info("[Flujo 4] Iniciando motor de Matchmaking (Compatibilidad Semántica + Prioridad Sub-atendidos). Donaciones en depósito a evaluar: {}, Necesidades activas: {}.",
                donacionesEnDeposito.size(), todasLasNecesidades.size());

        if (donacionesEnDeposito.isEmpty() || todasLasNecesidades.isEmpty()) {
            log.warn("[Flujo 4] Matchmaking sin pares suficientes para evaluar (donacionesEnDeposito={}, necesidades={}).",
                    donacionesEnDeposito.size(), todasLasNecesidades.size());
        }

        MatcheadorDonacion matcheador = new MatcheadorDonacion(List.of(
                new CompatibilidadSemantica(),
                new PrioridadSubAtendidos()
        ));
        int sugerenciasCreadas = 0;
        int sugerenciasActualizadas = 0;
        int sinCandidatos = 0;

        for (Donacion donacion : donacionesEnDeposito) {
            MatcheoSugerido nuevo = matcheador.seleccionarNecesidad(donacion, todasLasNecesidades);
            int candidatos = nuevo.getNecesidadesSugeridas() != null ? nuevo.getNecesidadesSugeridas().size() : 0;
            if (candidatos == 0) {
                sinCandidatos++;
            }
            MatcheoSugerido existentePendiente = existentes.stream()
                    .filter(m -> m.getDonacion() != null
                            && m.getDonacion().getId() != null
                            && m.getDonacion().getId().equals(donacion.getId())
                            && !Boolean.TRUE.equals(m.getYaFueSeleccionadoPorElAdministrador()))
                    .findFirst()
                    .orElse(null);

            if (existentePendiente != null) {
                existentePendiente.setNecesidadesSugeridas(new ArrayList<>(nuevo.getNecesidadesSugeridas()));
                sugerenciaMatchRepository.save(existentePendiente);
                sugerenciasActualizadas++;
                log.debug("[Flujo 4] Sugerencia de matcheo actualizada para donacionId={} (matcheoId={}): {} necesidades candidatas.",
                        donacion.getId(), existentePendiente.getId(), candidatos);
            } else {
                sugerenciaMatchRepository.save(nuevo);
                sugerenciasCreadas++;
                log.debug("[Flujo 4] Nueva sugerencia de matcheo generada para donacionId={}: {} necesidades candidatas.",
                        donacion.getId(), candidatos);
            }
        }

        log.info("[Flujo 4] Motor de Matchmaking finalizado en {} ms. Donaciones evaluadas: {}, Sugerencias creadas: {}, Sugerencias actualizadas: {}, Sin candidatos: {}.",
                System.currentTimeMillis() - inicioMs, donacionesEnDeposito.size(), sugerenciasCreadas, sugerenciasActualizadas, sinCandidatos);
    }

    @Override
    @Transactional
    public void seleccionarNecesidad(Long idMatcheo, Long idNecesidadRecibidora, AdministradorRequest request) {
        log.info("[Flujo 4] Confirmación manual de asignación recibida: idMatcheo={}, idNecesidad={}, autor='{}'.",
                idMatcheo, idNecesidadRecibidora, request != null ? request.autorDelCambio() : "null");

        Necesidad necesidad = entidadBeneficiariaService.findByNecesidadId(idNecesidadRecibidora);
        MatcheoSugerido matcheoSugerido = sugerenciaMatchRepository.findById(idMatcheo).orElseThrow(() -> {
            log.warn("[Flujo 4] Matcheo sugerido no encontrado: idMatcheo={}.", idMatcheo);
            return new ResourceNotFoundException("No se encontró el matcheo con ID: " + idMatcheo);
        });
        Donacion donacion = donacionRepository.findById(matcheoSugerido.getDonacion().getId()).orElseThrow(() -> {
            log.warn("[Flujo 4] Donación asociada al matcheo {} no encontrada: donacionId={}.",
                    idMatcheo, matcheoSugerido.getDonacion().getId());
            return new ResourceNotFoundException("No se encontró la donación con ID: " + matcheoSugerido.getDonacion().getId());
        });


        matcheoSugerido.setYaFueSeleccionadoPorElAdministrador(true);
        sugerenciaMatchRepository.save(matcheoSugerido);


        if (!donacion.puedeCambiarDeEstado(TipoDeEstado.ASIGNACION_REALIZADA)) {
            log.warn("[Flujo 4] Transición de estado inválida al asignar donacionId={}: estadoActual={}, estadoObjetivo={}.",
                    donacion.getId(), donacion.getUltimoEstado(), TipoDeEstado.ASIGNACION_REALIZADA);
            throw new BusinessException("Transición inválida: de " + donacion.getUltimoEstado() + " a " + TipoDeEstado.ASIGNACION_REALIZADA);
        }

        donacion.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.ASIGNACION_REALIZADA, AppClock.now().toLocalDate(), "Asignacion de Donacion", request.autorDelCambio()));
        donacion.asignarNecesidad(necesidad);

        this.entidadBeneficiariaService.guardarEntidad(necesidad.getEntidadBeneficiaria());

        donacionRepository.save(donacion);
        String razonSocialEntidad = necesidad.getEntidadBeneficiaria() != null
                ? necesidad.getEntidadBeneficiaria().getRazonSocial()
                : "Entidad Beneficiaria";
        log.info("[Flujo 4] Asignación confirmada: Donación #{} pasó a estado ASIGNACION_REALIZADA -> Entidad '{}' (necesidadId={}, matcheoId={}).",
                donacion.getId(), razonSocialEntidad, idNecesidadRecibidora, idMatcheo);

        try {
            log.debug("[Flujo 4] Actualizando asignación de donacionId={} en incentivos-service (entidad='{}')...",
                    donacion.getId(), razonSocialEntidad);
            incentivosClient.actualizarDonacion(donacion.getId(), necesidad.getEntidadBeneficiaria().getRazonSocial());
        } catch (Exception e) {
            log.warn("[Flujo 4] [Flujo Resiliencia] Servicio dependiente incentivos-service no responde al actualizar donacionId={}. Aplicando degradación funcional: {}",
                    donacion.getId(), e.getMessage());
        }

        try {
            log.debug("[Flujo 4] Notificando asignación de donacionId={} a logistica-service para planificación...", donacion.getId());
            logisticaClient.donacionAsignada(
                    donacion.getId(),
                    donacion.getIdDonante(),
                    donacion.getSubcategoria() != null ? donacion.getSubcategoria().getNombre() : "Sin subcategoría",
                    donacion.getCantidad(),
                    donacion.fechaMasProximaDeVencimiento(),
                    necesidad.getEntidadBeneficiaria().getRazonSocial(),
                    necesidad.getEntidadBeneficiaria().getId(),
                    necesidad.getEntidadBeneficiaria().getIdUsuarioAuth(),
                    necesidad.getEntidadBeneficiaria().getDireccion() != null ? necesidad.getEntidadBeneficiaria().getDireccion().getCalle() : "",
                    necesidad.getEntidadBeneficiaria().getDireccion() != null ? necesidad.getEntidadBeneficiaria().getDireccion().getLatitud() : null,
                    necesidad.getEntidadBeneficiaria().getDireccion() != null ? necesidad.getEntidadBeneficiaria().getDireccion().getLongitud() : null
            );
        } catch (Exception e) {
            log.warn("[Flujo 4] [Flujo Resiliencia] Servicio dependiente logistica-service no responde al notificar donacionId={}. Aplicando degradación funcional: {}",
                    donacion.getId(), e.getMessage());
        }

        // Notificaciones de asignación (Casos 2 y 3)
        try {
            // Mapear contactos de la entidad
            List<MedioDeContactoDto> contactosEntidad = new ArrayList<>();
            if (necesidad.getEntidadBeneficiaria().getContactos() != null) {
                contactosEntidad = necesidad.getEntidadBeneficiaria().getContactos().stream()
                        .map(contacto -> new MedioDeContactoDto(contacto.getValorDelContacto(), contacto.getTipoDeContacto().name()))
                        .collect(Collectors.toList());
            }

            // Notificar a la entidad beneficiaria
            if (!contactosEntidad.isEmpty()) {
                Long idUsuarioAuthEntidad = necesidad.getEntidadBeneficiaria() != null ? necesidad.getEntidadBeneficiaria().getIdUsuarioAuth() : null;
                log.info("[Flujo 4] Encolando notificación de asignación para Entidad Beneficiaria '{}' (idUsuarioAuth={}, canales={}).",
                        razonSocialEntidad, idUsuarioAuthEntidad, contactosEntidad.size());
                notificacionClient.notificarAsignacionEntidad(idUsuarioAuthEntidad, necesidad.getEntidadBeneficiaria().getRazonSocial(), contactosEntidad, donacion.getDescripcionGeneral(), donacion.getId());
            } else {
                log.warn("[Flujo 4] Entidad Beneficiaria '{}' sin medios de contacto; se omite notificación de asignación para donacionId={}.",
                        razonSocialEntidad, donacion.getId());
            }

            // Notificar al donante
            Donante donante = donanteService.obtenerDonante(donacion.getIdDonante());
            if (donante != null) {
                String nombreDonante = obtenerNombreDonante(donante);
                if (donante.getContactos() != null) {
                    List<MedioDeContactoDto> contactosDonante = donante.getContactos().stream()
                            .map(contacto -> new MedioDeContactoDto(contacto.getValorDelContacto(), contacto.getTipoDeContacto().name()))
                            .collect(Collectors.toList());

                    if (!contactosDonante.isEmpty()) {
                        log.info("[Flujo 4] Encolando notificación de asignación para Persona Donante '{}' (donanteId={}, idUsuarioAuth={}, canales={}).",
                                nombreDonante, donacion.getIdDonante(), donante.getIdUsuarioAuth(), contactosDonante.size());
                        notificacionClient.notificarAsignacionDonante(
                                donante.getIdUsuarioAuth(),
                                obtenerTipoDestinatario(donante),
                                nombreDonante,
                                contactosDonante,
                                donacion.getDescripcionGeneral(),
                                necesidad.getEntidadBeneficiaria().getRazonSocial(),
                                donacion.getId()
                        );
                    } else {
                        log.warn("[Flujo 4] Persona Donante '{}' (donanteId={}) sin medios de contacto; se omite notificación de asignación.",
                                nombreDonante, donacion.getIdDonante());
                    }
                }
            } else {
                log.warn("[Flujo 4] No se encontró donanteId={} al intentar notificar asignación de donacionId={}.",
                        donacion.getIdDonante(), donacion.getId());
            }
        } catch (Exception e) {
            log.warn("[Flujo 4] [Flujo Resiliencia] Error al publicar notificaciones de asignación para donacionId={} (degradación funcional): {}",
                    donacion.getId(), e.getMessage());
        }
    }

    @Override
    public void notificarDonanteEntidadBeneficiaria(List<InicioRutaEventDtoSalida> eventoInicioDeRuta) {
        log.info("[Flujo 6] Despachando notificaciones de entrega exitosa desde evento de logística a {} destinatario(s).",
                eventoInicioDeRuta != null ? eventoInicioDeRuta.size() : 0);
        for (InicioRutaEventDtoSalida dto : eventoInicioDeRuta) {
            MedioDeContacto medio = dto.medioDeContacto();
            List<MedioDeContactoDto> contactos = medio != null
                    ? List.of(new MedioDeContactoDto(medio.getValorDelContacto(), medio.getTipoDeContacto().name()))
                    : List.of();
            log.debug("[Flujo 6] Enviando notificación general de entrega exitosa a '{}' (tipo={}, idUsuarioAuth={}, contactos={}).",
                    dto.nombre(), dto.tipoDestinatario(), dto.idUsuarioAuth(), contactos.size());
            notificacionClient.enviarNotificacionGeneral(
                    dto.idUsuarioAuth(),
                    dto.tipoDestinatario() != null ? dto.tipoDestinatario() : "PERSONA_FISICA",
                    dto.nombre() != null ? dto.nombre() : "",
                    contactos,
                    dto.mensaje(),
                    dto.eventoOrigenId());
        }
    }

    @Override
    public void notificarInicioRuta(List<InicioRutaEventDtoSalida> eventoInicioDeRuta) {
        log.info("[Flujo 5] Despachando notificaciones de inicio de ruta a {} destinatario(s) con enlace al mapa de seguimiento.",
                eventoInicioDeRuta != null ? eventoInicioDeRuta.size() : 0);
        for (InicioRutaEventDtoSalida dto : eventoInicioDeRuta) {
            MedioDeContacto medio = dto.medioDeContacto();
            List<MedioDeContactoDto> contactos = medio != null
                    ? List.of(new MedioDeContactoDto(medio.getValorDelContacto(), medio.getTipoDeContacto().name()))
                    : List.of();
            String tipoDest = dto.tipoDestinatario() != null ? dto.tipoDestinatario() : "PERSONA_FISICA";
            String urlSeguimiento = "ENTIDAD".equalsIgnoreCase(tipoDest)
                    ? "/entidadBeneficiaria/donacionesEnMovimiento"
                    : "/personaDonante/mapaDonaciones";
            if (contactos.isEmpty()) {
                log.warn("[Flujo 5] Destinatario '{}' (tipo={}, idUsuarioAuth={}) sin medio de contacto para notificación de inicio de ruta.",
                        dto.nombre(), tipoDest, dto.idUsuarioAuth());
            } else {
                log.debug("[Flujo 5] Enviando notificación INICIO_RUTA a '{}' (tipo={}, idUsuarioAuth={}, urlSeguimiento='{}').",
                        dto.nombre(), tipoDest, dto.idUsuarioAuth(), urlSeguimiento);
            }
            notificacionClient.notificarInicioRuta(
                    dto.idUsuarioAuth(),
                    tipoDest,
                    dto.nombre() != null ? dto.nombre() : "",
                    contactos,
                    urlSeguimiento,
                    dto.mensaje(),
                    dto.eventoOrigenId());
        }
    }

    @Override
    public void notificarEntregaFallida(List<InicioRutaEventDtoSalida> eventoEntregaFallida) {
        String nombreEntidadReal = eventoEntregaFallida.stream()
                .filter(e -> "ENTIDAD".equalsIgnoreCase(e.tipoDestinatario()) && e.nombre() != null && !e.nombre().isBlank())
                .map(InicioRutaEventDtoSalida::nombre)
                .findFirst()
                .orElse("Entidad Beneficiaria");

        log.info("[Flujo Error 3] Despachando notificaciones de entrega fallida a {} destinatario(s) (entidad='{}').",
                eventoEntregaFallida.size(), nombreEntidadReal);

        for (InicioRutaEventDtoSalida dto : eventoEntregaFallida) {
            MedioDeContacto medio = dto.medioDeContacto();
            List<MedioDeContactoDto> contactos = medio != null
                    ? List.of(new MedioDeContactoDto(medio.getValorDelContacto(), medio.getTipoDeContacto().name()))
                    : List.of();
            String tipoDest = dto.tipoDestinatario() != null ? dto.tipoDestinatario() : "PERSONA_FISICA";
            String nombre = dto.nombre() != null ? dto.nombre() : "";
            String motivoLimpio = dto.mensaje();
            if (motivoLimpio != null && motivoLimpio.contains(": ")) {
                motivoLimpio = motivoLimpio.substring(motivoLimpio.indexOf(": ") + 2).trim();
            }
            if (contactos.isEmpty()) {
                log.warn("[Flujo Error 3] Destinatario '{}' (tipo={}, idUsuarioAuth={}) sin medio de contacto registrado para notificación de entrega fallida.",
                        nombre, tipoDest, dto.idUsuarioAuth());
            } else {
                log.debug("[Flujo Error 3] Publicando notificación ENTREGA_FALLIDA para '{}' (tipo={}, idUsuarioAuth={}, entidad='{}', motivo='{}').",
                        nombre, tipoDest, dto.idUsuarioAuth(), nombreEntidadReal, motivoLimpio);
            }
            notificacionClient.notificarEntregaFallida(
                    dto.idUsuarioAuth(),
                    tipoDest,
                    nombre,
                    contactos,
                    "ENTIDAD".equalsIgnoreCase(tipoDest) ? nombre : nombreEntidadReal,
                    motivoLimpio,
                    dto.mensaje(),
                    dto.eventoOrigenId());
        }
    }

    private String obtenerNombreDonante(Donante donante) {
        if (donante instanceof Humana h) {
            return h.getNombre() + " " + h.getApellido();
        } else if (donante instanceof Juridica j) {
            return j.getRazonSocial();
        }
        return "Donante";
    }

    private String obtenerTipoDestinatario(Donante donante) {
        return (donante instanceof Juridica) ? "PERSONA_JURIDICA" : "PERSONA_FISICA";
    }

    @Override
    public MedioDeContacto recuperarMedioContactoDonante(Long id) {
        Donante donante = donanteService.obtenerDonante(id);
        if (donante == null || donante.getContactos() == null || donante.getContactos().isEmpty()) {
            return null;
        }
        return donante.getContactos().stream()
                .filter(c -> c.getTipoDeContacto() == ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto.EMAIL)
                .findFirst()
                .orElseGet(() -> donante.getContactos().stream()
                        .filter(c -> Boolean.TRUE.equals(c.getEsPreferido()))
                        .findFirst()
                        .orElse(donante.getContactos().get(0)));
    }

    @Override
    public MedioDeContacto recuperarMedioContactoEntidadBeneficiaria(String razonSocial) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.findByRazonSocial(razonSocial);
        if (entidadBeneficiaria == null || entidadBeneficiaria.getContactos() == null || entidadBeneficiaria.getContactos().isEmpty()) {
            return null;
        }
        return entidadBeneficiaria.getContactos().stream()
                .filter(c -> c.getTipoDeContacto() == ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto.EMAIL)
                .findFirst()
                .orElseGet(() -> entidadBeneficiaria.getContactos().stream()
                        .filter(c -> Boolean.TRUE.equals(c.getEsPreferido()))
                        .findFirst()
                        .orElse(entidadBeneficiaria.getContactos().get(0)));
    }

    @Override
    public List<CasoExitoResponse> obtenerCasosExito() {
        List<CasoExitoResponse> casos = donacionRepository.findAll().stream()
                .filter(d -> d.getEstadosDeDonaciones() != null
                        && !d.getEstadosDeDonaciones().isEmpty()
                        && d.getUltimoEstado() == TipoDeEstado.ENTREGADA)
                .map(d -> {
                    EntidadBeneficiaria entidad = d.getNecesidad() != null ? d.getNecesidad().getEntidadBeneficiaria() : null;
                    String nombreEntidad = entidad != null ? entidad.getRazonSocial() : "Comedor Comunitario";
                    String direccion = (entidad != null && entidad.getDireccion() != null)
                            ? entidad.getDireccion().getCalle() : "CABA";
                    Double lat = (entidad != null && entidad.getDireccion() != null && entidad.getDireccion().getLatitud() != null)
                            ? entidad.getDireccion().getLatitud() : -34.6037;
                    Double lng = (entidad != null && entidad.getDireccion() != null && entidad.getDireccion().getLongitud() != null)
                            ? entidad.getDireccion().getLongitud() : -58.3816;
                    String subNombre = d.getSubcategoria() != null ? d.getSubcategoria().getNombre() : "Donación";
                    String unidad = d.getSubcategoria() != null ? d.getSubcategoria().getUnidadDeMedida() : "unid";
                    String titulo = subNombre + " x" + d.getCantidad().intValue() + " " + unidad;
                    return new CasoExitoResponse(
                            d.getId(),
                            titulo,
                            d.getDescripcionGeneral(),
                            nombreEntidad,
                            direccion,
                            lat,
                            lng,
                            d.getFotoEntrega(),
                            d.fechaUltimoEstado()
                    );
                })
                .collect(Collectors.toList());
        long conFoto = casos.stream().filter(c -> c.fotoEntrega() != null && !c.fotoEntrega().isBlank()).count();
        log.debug("[Flujo 6] Consulta de casos de éxito resuelta: {} donaciones en estado ENTREGADA ({} con foto de constancia).",
                casos.size(), conFoto);
        return casos;
    }

    @Override
    public DonacionResponse obtenerDonacionPorId(Long idDonacion) {
        return mapearDonacionResponse(this.donacionRepository.findById(idDonacion).orElseThrow(()->new ResourceNotFoundException("No se encontró la donación")));
    }
}
