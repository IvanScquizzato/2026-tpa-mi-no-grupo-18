package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteService donanteService;
    private final DonanteRepository donanteRepository;
    private final MensajeDifusionRepository mensajeDifusionRepository;

    public DonacionServiceImpl(DonacionRepository donacionRepository, DonanteService donanteService, MensajeDifusionRepository mensajeDifusionRepository, DonanteRepository donanteRepository) {
        this.donacionRepository = donacionRepository;
        this.donanteService = donanteService;
        this.mensajeDifusionRepository = mensajeDifusionRepository;
        this.donanteRepository = donanteRepository;
    }

    @Override
    public Donacion agregarDonacion(CrearDonacionRequest donacionReq) {
        Donante donante = donanteService.findById(donacionReq.idDonante())
                .orElseThrow(() -> new RuntimeException("Donante "+donacionReq.idDonante() +" no encontrado en incentivos"));

        Donacion donacion = new Donacion();
        if (donacionReq.idDonacion() != null){
            donacion.setId(donacionReq.idDonacion());
        }
        donacion.setFecha(donacionReq.fechaCreacion());
        donacion.setCantidadDeBien(donacionReq.CantidadDeBien() != null ? donacionReq.CantidadDeBien().intValue() : 0);
        donacion.setIdDonante(donacionReq.idDonante());
        donacion.setCategoria(donacionReq.categoria());
        donacion.setFechaDeRecepcion(null);
        donacion.setFueRecibida(true);

        CategoriaDonante categoriaAntes = donante.getCategoria();
        int misionesAntes = donante.getMisionesCompletadas().size();

        donante.registrarDonacion(donacion);
        donante.completarMisionSiCompletada();

        int misionesDespues = donante.getMisionesCompletadas().size();
        CategoriaDonante categoriaDespues = donante.getCategoria();

        this.verificarNotificarCambioCategoria(categoriaAntes, categoriaDespues);
        this.verificarNotificarMisionCompletada(donante, misionesAntes, misionesDespues);

        donacionRepository.guardar(donacion);
        donanteService.guardarDonante(donante);
        return donacion;
    }

    @Override
    public Donacion actualizarDonacion(Long idDonacion, String nombreDeLaEntidad) {
        try {
            Donacion donacionFromDb = this.findById(idDonacion);
            donacionFromDb.setNombreDeLaEntidadQueRecibe(nombreDeLaEntidad);
            donacionFromDb.setFechaDeRecepcion(LocalDate.now());
            donacionFromDb.setFueRecibida(true);
            Donante donante = donanteService.findById(donacionFromDb.getIdDonante())
                    .orElseThrow(() -> new RuntimeException("Donante no encontrado al actualizar la recepcion"));

            CategoriaDonante categoriaAntes = donante.getCategoria();
            int misionesAntes = donante.getMisionesCompletadas().size();

            donante.completarMisionSiCompletada();

            int misionesDespues = donante.getMisionesCompletadas().size();
            CategoriaDonante categoriaDespues = donante.getCategoria();

            this.verificarNotificarCambioCategoria(categoriaAntes, categoriaDespues);
            this.verificarNotificarMisionCompletada(donante, misionesAntes, misionesDespues);

            this.donacionRepository.actualizar(donacionFromDb);
            this.donanteService.guardarDonante(donante);
            return donacionFromDb;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void verificarNotificarCambioCategoria(CategoriaDonante categoriaAntes, CategoriaDonante categoriaDespues) {
        boolean cambioCategoria = false;
        if (categoriaAntes == null && categoriaDespues != null) {
            cambioCategoria = true;
        } else if (categoriaAntes != null && categoriaDespues == null) {
            cambioCategoria = true;
        } else if (categoriaAntes != null && categoriaDespues != null) {
            cambioCategoria = !categoriaAntes.getNombre().equals(categoriaDespues.getNombre());
        }

        if (cambioCategoria) {
            // TODO: Notificar cambio de categoría
        }
    }

    private void verificarNotificarMisionCompletada(Donante donante, int misionesAntes, int misionesDespues) {
        //TODO NOTI MISION BROKER
        if (misionesAntes < misionesDespues) {
            MisionCompletada ultimaMision = donante.getMisionesCompletadas().get(misionesDespues - 1);
            MensajeDifusion mensaje = new MensajeDifusion(donante.getId().toString(), ultimaMision.getInsigniaOtorgada().getDescripcion(), ultimaMision.getNombre());
            mensajeDifusionRepository.guardarMensaje(mensaje);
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
