package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.events.IncentivoActualizadoPublisher;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteService donanteService;
    private final IncentivoActualizadoPublisher incentivoActualizadoPublisher;

    public DonacionServiceImpl(
        DonacionRepository donacionRepository,
        DonanteService donanteService,
        IncentivoActualizadoPublisher incentivoActualizadoPublisher) {
        this.donacionRepository = donacionRepository;
        this.donanteService = donanteService;
        this.incentivoActualizadoPublisher = incentivoActualizadoPublisher;
    }

    @Override
    @Transactional
    public Donacion agregarDonacion(CrearDonacionRequest donacionReq) {
        log.debug("[Flujo 3] Buscando donante idDonante={} en incentivos-service para replicar donacionId={}.",
                donacionReq.idDonante(), donacionReq.idDonacion());
        Donante donante = donanteService.findById(donacionReq.idDonante())
                .orElseThrow(() -> {
                    log.warn("[Flujo 3] Donante idDonante={} no encontrado en incentivos-service al intentar registrar donacionId={}.",
                            donacionReq.idDonante(), donacionReq.idDonacion());
                    return new RuntimeException("Donante "+donacionReq.idDonante() +" no encontrado en incentivos");
                });

        Donacion donacion = donacionReq.idDonacion() != null
                ? donacionRepository.findByIdDonacionDonacionesService(donacionReq.idDonacion()).orElse(null)
                : null;

        if (donacion == null) {
            donacion = new Donacion(
                donacionReq.fechaCreacion(),
                donacionReq.CantidadDeBien(),
                donacionReq.categoria(),
                donacionReq.idDonacion(),
                donante,
                (donacionReq.entidadBeneficiaria() != null ? donacionReq.entidadBeneficiaria().toString():null)
            );
        } else {
            donacion.setFechaDeCreacion(donacionReq.fechaCreacion());
            donacion.setCantidadDeBien(donacionReq.CantidadDeBien());
            donacion.setCategoria(donacionReq.categoria());
            donacion.setDonante(donante);
            if (donacionReq.entidadBeneficiaria() != null) {
                donacion.setEntidadBeneficiariaId(donacionReq.entidadBeneficiaria().toString());
            }
        }

        String claveDonacion = donante.claveDonacion(donacion);
        boolean yaRegistrada = donante.getDonaciones().stream()
                .anyMatch(registrada -> donante.claveDonacion(registrada).equals(claveDonacion));
        if (!yaRegistrada) {
            donante.registrarDonacion(donacion);
        }
        donante.completarMisionSiCompletadaYGenerarNotificaciones();

        donacionRepository.save(donacion);
        donanteService.guardarDonante(donante);
        incentivoActualizadoPublisher.publicarDespuesDelCommit(
            donante,
            IncentivoActualizadoPublisher.MOTIVO_DONACION_REGISTRADA);
        log.info("[Flujo 3] Donación replicada en incentivos-service: idDonacion={}, idDonante={}, cantidad={}, categoría='{}'. Progreso de misión evaluado.",
                donacionReq.idDonacion(), donacionReq.idDonante(), donacionReq.CantidadDeBien(), donacionReq.categoria());
        return donacion;
    }

    @Override
    @Transactional
    public Donacion marcarDonacionComoRecibida(Long idDonacion, String entidadId) {
        try {
            log.debug("[Flujo 4] [Flujo 6] Buscando donacionId={} en incentivos-service para actualizar entidadBeneficiaria='{}'.",
                    idDonacion, entidadId);
            Donacion donacionFromDb = this.donacionRepository.findByIdDonacionDonacionesService(idDonacion)
                    .orElseGet(() -> this.donacionRepository.findById(idDonacion)
                            .orElseThrow(() -> {
                                log.warn("[Flujo 4] [Flujo 6] Donación no encontrada en incentivos-service: idDonacion={}.", idDonacion);
                                return new RuntimeException("Donacion no encontrada con ID: " + idDonacion);
                            }));
            donacionFromDb.marcarComoRecibida(entidadId);

            Donante donante = donacionFromDb.getDonante();
            if (donante != null) {
                donante.completarMisionSiCompletadaYGenerarNotificaciones();
                this.donanteService.guardarDonante(donante);
                incentivoActualizadoPublisher.publicarDespuesDelCommit(
                    donante,
                    IncentivoActualizadoPublisher.MOTIVO_DONACION_RECIBIDA);
            }

            this.donacionRepository.save(donacionFromDb);
            log.info("[Flujo 4] [Flujo 6] Donación idDonacion={} actualizada con entidadBeneficiaria='{}' en incentivos-service (donanteId={}); misiones reevaluadas.",
                    idDonacion, entidadId, donante != null ? donante.getId() : null);
            return donacionFromDb;
        } catch (Exception e) {
            log.error("[Flujo 4] [Flujo 6] Error al actualizar donacionId={} en incentivos-service: {}", idDonacion, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Donacion findById(Long idDonacion) throws Exception {
        return this.donacionRepository.findById(idDonacion)
                .or(() -> this.donacionRepository.findByIdDonacionDonacionesService(idDonacion))
                .orElseThrow();
    }

    @Override
    public List<Donacion> findAllByUserId(Long idDonante) {
        return this.donacionRepository.findAllByDonante_Id(idDonante);
    }

    @Override
    public List<Donacion> findAll() {
        return this.donacionRepository.findAll();
    }
}
