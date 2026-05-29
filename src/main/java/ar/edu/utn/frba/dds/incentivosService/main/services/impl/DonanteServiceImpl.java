package ar.edu.utn.frba.dds.incentivosService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.FactoryCategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.TipoCategoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DonanteServiceImpl implements DonanteService {
    private final DonanteRepository donanteRepository;

    public DonanteServiceImpl(DonanteRepository donanteRepository) {
        this.donanteRepository = donanteRepository;
    }

    @Override
    public Donante agregarDonante(CrearDonanteRequest donanteRequest) {
        Donante donante = new Donante();
        donante.setId(donanteRequest.id());
        donante.setDonaciones(new ArrayList<>());
        donante.setMisionesCompletadas(new ArrayList<>());
        donante.setInsignias(new ArrayList<>());
        donante.setCategoria(
                FactoryCategoriaDonante.crearCategoriaDonante(donante, TipoCategoria.COLABORADOR)
        );
        this.donanteRepository.guardar(donante);
        System.out.println("Donante " + donante.getId() + " agregado");
        return donante;
    }

    @Override
    public Optional<Donante> findById(Long id) {
        return this.donanteRepository.findById(id);
    }

    @Override
    public Donante guardarDonante(Donante donante) {
        this.donanteRepository.guardar(donante);
        return donante;
    }

    @Override
    public List<Donante> findAll() {
        return this.donanteRepository.findAll();
    }

}
