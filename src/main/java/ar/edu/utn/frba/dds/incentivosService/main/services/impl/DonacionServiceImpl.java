package ar.edu.utn.frba.dds.incentivosService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Categoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Subcategoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteService donanteService;
    private final MensajeDifusionRepository mensajeDifusionRepository;

    public DonacionServiceImpl(DonacionRepository donacionRepository, DonanteService donanteService, MensajeDifusionRepository mensajeDifusionRepository) {
        this.donacionRepository = donacionRepository;
        this.donanteService = donanteService;
        this.mensajeDifusionRepository = mensajeDifusionRepository;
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
        donacion.setCantidadDeBien(donacionReq.CantidadDeBien().intValue());
        donacion.setIdDonante(donacionReq.idDonante());

        Categoria categoria = new Categoria();
        categoria.setNombre(donacionReq.categoria());

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setNombre(donacionReq.subcategoria());
        subcategoria.setCategoria(categoria);

        donacion.setSubcategoria(subcategoria);
        donacion.setFueRecibida(false);

        donante.registrarDonacion(donacion);
        int misionesAntes = donante.getMisionesCompletadas().size();
        donante.completarMisionSiEstaCompleta();
        int misionesDespues = donante.getMisionesCompletadas().size();
        if (misionesAntes < misionesDespues) {
            Mision ultimaMision = donante.getMisionesCompletadas().get(misionesDespues - 1);
            MensajeDifusion mensaje = new MensajeDifusion(donante.getId().toString(), ultimaMision.getInsignia().getDescripcion(), ultimaMision.getClass().getSimpleName());
            mensajeDifusionRepository.guardarMensaje(mensaje);
        }
        donacionRepository.guardar(donacion);
        donanteService.guardarDonante(donante);
        return donacion;
    }

    @Override
    public Donacion actualizarDonacion(ActualizarDonacionRequest donacion) {
        try {
            Donacion donacionFromDb = this.findById(donacion.idDonacion());
            EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria();
            entidadBeneficiaria.setRazonSocial(donacion.razonSocialEntidadBeneficiaria());
            donacionFromDb.setEntidadBeneficiaria(entidadBeneficiaria);
            this.donacionRepository.actualizar(donacionFromDb);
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
