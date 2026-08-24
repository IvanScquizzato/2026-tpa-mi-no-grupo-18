package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteService donanteService;

    public DonacionServiceImpl(DonacionRepository donacionRepository, DonanteService donanteService) {
        this.donacionRepository = donacionRepository;
        this.donanteService = donanteService;
    }

    @Override
    public Donacion agregarDonacion(CrearDonacionRequest donacionReq) {
        Donante donante = donanteService.findById(donacionReq.idDonante())
                .orElseThrow(() -> new RuntimeException("Donante "+donacionReq.idDonante() +" no encontrado en incentivos"));

        Donacion donacion = new Donacion(
            donacionReq.fechaCreacion(),
            donacionReq.CantidadDeBien(),
            donacionReq.categoria(),
            donacionReq.idDonacion(),
            donacionReq.idDonante(),
            (donacionReq.entidadBeneficiaria() != null ? donacionReq.entidadBeneficiaria().toString():null)
        );

        donante.registrarDonacion(donacion);
        donante.completarMisionSiCompletadaYGenerarNotificaciones();

        donacionRepository.guardar(donacion);
        donanteService.guardarDonante(donante);
        return donacion;
    }

    @Override
    public Donacion marcarDonacionComoRecibida(Long idDonacion, String entidadId) {
        try {
            Donacion donacionFromDb = this.findById(idDonacion);
            donacionFromDb.marcarComoRecibida(entidadId);

            Donante donante = donanteService.findById(donacionFromDb.getIdDonante())
                    .orElseThrow(() -> new RuntimeException("Donante no encontrado al actualizar la recepcion"));

            donante.completarMisionSiCompletadaYGenerarNotificaciones();

            this.donacionRepository.actualizar(donacionFromDb);
            this.donanteService.guardarDonante(donante);
            return donacionFromDb;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Donacion findById(Long idDonacion) throws Exception {
        return this.donacionRepository.findById(idDonacion).orElseThrow();
    }

    @Override
    public List<Donacion> findAllByUserId(Long idDonante) {
        return this.donacionRepository.findAllByUserId(idDonante);
    }

    @Override
    public List<Donacion> findAll() {
        return this.donacionRepository.findAll();
    }
}
