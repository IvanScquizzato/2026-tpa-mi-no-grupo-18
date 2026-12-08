package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CategoriaDonanteDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.EstadoGeneralResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.PublicacionResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MisionDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.ProgresoMisionDto;
import ar.edu.utn.frba.dds.incentivos.main.events.IncentivoActualizadoPublisher;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.Paquete;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N.PaqueteN8N;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class IncentivoServiceImpl implements IncentivoService {

  private final DonacionService donacionService;
  private final DonanteService donanteService;
  private final RankingService rankingService;
  private final IncentivoActualizadoPublisher incentivoActualizadoPublisher;

  public IncentivoServiceImpl(
    DonacionService donacionService,
    DonanteService donanteService,
    RankingService rankingService,
    IncentivoActualizadoPublisher incentivoActualizadoPublisher
  ) {
    this.donacionService = donacionService;
    this.donanteService = donanteService;
    this.rankingService = rankingService;
    this.incentivoActualizadoPublisher = incentivoActualizadoPublisher;
  }

  @Override
  public MetricasUsuarioResponse getMetricasUsuario(
    Long id,
    YearMonth fechaLimite,
    YearMonth mesInicio,
    YearMonth mesFin
  ) {
    Donante donante = this.donanteService
      .findById(id)
      .orElseThrow(() -> {
        log.warn(
          "[Flujo 8] Donante no encontrado al calcular métricas de impacto: donanteId={}.",
          id
        );
        return new BusinessException("No existe ese donante");
      });

    Map<String, Number> donacionesPorPeriodo = this.donacionesPorPeriodo(
      donante,
      fechaLimite
    );

    Map<String, Number> comparacionDeMeses =
      mesInicio != null && mesFin != null
        ? this.compararMeses(donante, mesInicio, mesFin)
        : null;

    Number numeroTotalDeOrganizacionesQueAyudo =
      donante.getTotalEntidadesBeneficiariasQueRecibieron();

    Number posicionEnRankingDeDonantes =
      this.rankingService.buscarPosicionDonanteEnRanking(id);

    log.debug(
      "[Flujo 8] Métricas calculadas para donanteId={} ('{}'): donacionesEfectivizadas={}, periodosHistoricos={}, organizacionesAyudadas={}, posicionRanking={}.",
      id,
      donante.getNombreUsuario(),
      donante.getCantidadDonacionesEfectivizadas(),
      donacionesPorPeriodo.size(),
      numeroTotalDeOrganizacionesQueAyudo,
      posicionEnRankingDeDonantes
    );
    return new MetricasUsuarioResponse(
      donante.getCantidadDonacionesEfectivizadas(),
      posicionEnRankingDeDonantes,
      donacionesPorPeriodo,
      comparacionDeMeses,
      numeroTotalDeOrganizacionesQueAyudo
    );
  }

  @Override
  @Transactional(readOnly = true)
  public EstadoGeneralResponse getEstadoGeneral(Long id) {
    Donante donante = this.donanteService
      .findById(id)
      .orElseThrow(() -> new BusinessException("No existe ese donante"));

    CategoriaDonante categoriaActual = donante.getCategoria();
    CategoriaDonante categoriaSiguiente = buscarCategoriaSiguiente(
      donante,
      categoriaActual
    );

    Mision misionActual = donante.getMisionActual();
    ProgresoMision progreso = donante.getProgresoMisionActual();
    if (progreso == null && misionActual != null) {
      progreso = misionActual.calcularProgreso(donante);
    }

    int completadas = (int) (
      donante.getMisionesCompletadas() != null
        ? donante
            .getMisionesCompletadas()
            .stream()
            .filter(mc -> mismaCategoria(mc.getCategoria(), categoriaActual))
            .count()
        : 0
    );
    int requeridas =
      categoriaActual != null &&
      categoriaActual.getCantidadDeMisionesACompletar() != null
        ? categoriaActual.getCantidadDeMisionesACompletar()
        : 0;

    return new EstadoGeneralResponse(
      mapCategoria(categoriaActual),
      mapCategoria(categoriaSiguiente),
      mapMision(misionActual),
      mapProgreso(progreso),
      completadas,
      requeridas
    );
  }

  private CategoriaDonante buscarCategoriaSiguiente(
    Donante donante,
    CategoriaDonante categoriaActual
  ) {
    Mision mision = donante.getMisionActual();
    while (mision != null) {
      if (
        mision.getCategoria() != null &&
        !mismaCategoria(mision.getCategoria(), categoriaActual)
      ) {
        return mision.getCategoria();
      }
      mision = mision.getMisionSiguiente();
    }
    return null;
  }

  private boolean mismaCategoria(CategoriaDonante a, CategoriaDonante b) {
    if (a == null || b == null) {
      return false;
    }
    if (a.getId() != null && b.getId() != null) {
      return Objects.equals(a.getId(), b.getId());
    }
    return Objects.equals(a.getNombre(), b.getNombre());
  }

  private CategoriaDonanteDto mapCategoria(CategoriaDonante categoria) {
    if (categoria == null) {
      return null;
    }
    return new CategoriaDonanteDto(
      categoria.getNombre(),
      categoria.getCantidadDeMisionesACompletar()
    );
  }

  private MisionDto mapMision(Mision mision) {
    if (mision == null) {
      return null;
    }
    return new MisionDto(
      mision.getNombre(),
      mision.getInsignia() != null
        ? InsigniaResponse.from(mision.getInsignia())
        : null
    );
  }

  private ProgresoMisionDto mapProgreso(ProgresoMision progreso) {
    if (progreso == null) {
      return null;
    }
    return new ProgresoMisionDto(
      progreso.getProgreso(),
      progreso.getCantidadActual(),
      progreso.getCantidadObjetivo()
    );
  }

  @Override
  @Transactional
  public void reiniciarMisionesMensuales() {
    List<Donante> donantes = this.donanteService.findAll();
    YearMonth mesActual = YearMonth.now().minusMonths(1);
    int reiniciadas = 0;
    for (Donante donante : donantes) {
      Mision misionActual = donante.getMisionActual();
      if (misionActual != null && misionActual.esDeRacha()) {
        if (!donante.donoEnMes(mesActual)) {
          donante.reiniciarMision();
          this.donanteService.guardarDonante(donante);
          this.incentivoActualizadoPublisher.publicarDespuesDelCommit(
            donante,
            IncentivoActualizadoPublisher.MOTIVO_MISION_REINICIADA
          );
          reiniciadas++;
          log.debug(
            "[Flujo 8] Misión de racha reiniciada por falta de donación en {} para donanteId={} ('{}').",
            mesActual,
            donante.getId(),
            donante.getNombreUsuario()
          );
        }
      }
    }
    log.info(
      "[Flujo 8] Evaluación mensual de misiones de racha completada (mesEvaluado={}): donantesEvaluados={}, misionesReiniciadas={}.",
      mesActual,
      donantes.size(),
      reiniciadas
    );
  }

  @Override
  public List<MisionCompletada> getMisionesCompletadasPorDonante(Long id) {
    Donante donante = this.donanteService.findById(id).orElseThrow();
    return donante.getMisionesCompletadas();
  }

  @Override
  public List<Insignia> getInsigniasDonante(Long id) {
    return this.donanteService.findById(id).orElseThrow().getInsignias();
  }

  @Override
  public List<InsigniaResponse> getInsigniasConPublicacion(Long id) {
    Donante donante = this.donanteService.findById(id).orElseThrow();
    Map<String, PaqueteN8N> publicaciones = new HashMap<>();

    donante.getPaquetesPendientes().stream()
        .filter(PaqueteN8N.class::isInstance)
        .map(PaqueteN8N.class::cast)
        .sorted(Comparator.comparing(
            Paquete::getFechaDeCreacion,
            Comparator.nullsFirst(Comparator.naturalOrder())))
        .forEach(paquete -> {
          if (paquete.getMensajeJson() != null) {
            publicaciones.put(paquete.getMensajeJson().get("nombreInsignia"), paquete);
          }
        });

    return donante.getInsignias().stream()
        .map(insignia -> {
          PaqueteN8N paquete = publicaciones.get(insignia.getDescripcion());
          PublicacionResponse publicacion = paquete == null
              ? null
              : new PublicacionResponse(
                  estadoPublicacion(paquete),
                  paquete.getCantidadDeIntentos(),
                  paquete.getEvidenciaUrl(),
                  paquete.getUltimoError());
          return InsigniaResponse.from(insignia, publicacion);
        })
        .toList();
  }

  private String estadoPublicacion(PaqueteN8N paquete) {
    if (paquete.getEstado() == null) {
      return null;
    }
    return paquete.getEstado() == PaqueteN8N.EstadoMensaje.ENVIADO
        ? "ENVIADA"
        : paquete.getEstado().name();
  }

  @Override
  public Map<String, Number> donacionesPorPeriodo(
    Donante donante,
    YearMonth fechaLimite
  ) {
    List<Donacion> efectivizadas = donante.getDonaciones() == null
      ? List.of()
      : donante.getDonaciones().stream()
          .filter(donacion -> Boolean.TRUE.equals(donacion.getFueRecibida()))
          .toList();

    if (efectivizadas.isEmpty()) {
      return Map.of();
    }

    YearMonth fin = fechaLimite != null
      ? fechaLimite
      : YearMonth.from(AppClock.now());
    YearMonth inicio = fin.minusMonths(11);

    Map<YearMonth, Set<String>> clavesPorMes = new HashMap<>();
    for (Donacion donacion : efectivizadas) {
      YearMonth mes = YearMonth.from(donacion.getFechaDeCreacion());
      if (mes.isBefore(inicio) || mes.isAfter(fin)) {
        continue;
      }
      clavesPorMes
        .computeIfAbsent(mes, clave -> new HashSet<>())
        .add(donante.claveDonacion(donacion));
    }

    Map<String, Number> resultado = new TreeMap<>();
    YearMonth actual = inicio;
    while (actual.isBefore(fin) || actual.equals(fin)) {
      Set<String> claves = clavesPorMes.get(actual);
      resultado.put(actual.toString(), claves != null ? claves.size() : 0);
      actual = actual.plusMonths(1);
    }
    return resultado;
  }

  @Override
  public Map<String, Number> compararMeses(
    Donante donante,
    YearMonth mesInicio,
    YearMonth mesFin
  ) {
    if (donante.getDonaciones() == null || donante.getDonaciones().isEmpty()) {
      return Map.of();
    }
    int donacionesMesInicio = contarDonacionesEfectivizadas(donante, mesInicio);
    int donacionesMesFin = contarDonacionesEfectivizadas(donante, mesFin);
    Map<String, Number> resultado = new HashMap<>();
    resultado.put(mesInicio.toString(), donacionesMesInicio);
    resultado.put(mesFin.toString(), donacionesMesFin);
    return resultado;
  }

  private int contarDonacionesEfectivizadas(Donante donante, YearMonth periodo) {
    return (int) donante.getDonaciones().stream()
      .filter(donacion -> Boolean.TRUE.equals(donacion.getFueRecibida()))
      .filter(donacion -> YearMonth.from(donacion.getFechaDeCreacion()).equals(periodo))
      .map(donante::claveDonacion)
      .distinct()
      .count();
  }
}
