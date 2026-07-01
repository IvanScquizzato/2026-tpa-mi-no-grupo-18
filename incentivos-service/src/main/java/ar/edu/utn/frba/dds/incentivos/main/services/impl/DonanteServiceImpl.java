package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.*;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.MedioDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.TipoDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionDonacionesExitosas;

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
    public DonanteResponse agregarDonante(CrearDonanteRequest donanteRequest) {
        System.out.println("agregarDonante recibido: ID=" + donanteRequest.id() + ", contactos=" + donanteRequest.contactos());
        try {
            Optional<Donante> existing = this.donanteRepository.findById(donanteRequest.id());
            if (existing.isPresent()) {
                Donante donante = existing.get();
                if (donanteRequest.contactos() != null) {
                    List<MedioDeContacto> contactos = donanteRequest.contactos().stream()
                        .map(c -> {
                            TipoDeContacto tipo = null;
                            if (c.tipo() != null) {
                                try {
                                    tipo = TipoDeContacto.valueOf(c.tipo().toUpperCase());
                                } catch (IllegalArgumentException e) {
                                    System.err.println("Tipo de contacto invalido: " + c.tipo());
                                }
                            }
                            return new MedioDeContacto(tipo, c.valor());
                        })
                        .toList();
                    donante.setMedioContacto(new ArrayList<>(contactos));
                }
                this.donanteRepository.guardar(donante);
                System.out.println("Donante " + donante.getId() + " ya existia, contactos actualizados");
                return mapToResponse(donante);
            }

            Donante donante = new Donante();
            donante.setId(donanteRequest.id());
            donante.setDonaciones(new ArrayList<>());
            donante.setMisionesCompletadas(new ArrayList<>());
            donante.setInsignias(new ArrayList<>());
            donante.setCategoria(
                    new CategoriaDonante("COLABORADOR", null, 1)
            );

            // Inicializamos con la mision inicial por defecto
            Insignia insignia1 = new Insignia("Insignia de Donador Novato (1 donación exitosa)");
            Mision mision1 = new MisionDonacionesExitosas(insignia1, 1.0);
            Insignia insignia2 = new Insignia("Insignia de Donador Avanzado (5 donaciones exitosas)");
            Mision mision2 = new MisionDonacionesExitosas(insignia2, 5.0);
            mision1.setMisionSiguiente(mision2);
            mision2.setMisionAnterior(mision1);
            mision1.setCategoria(donante.getCategoria());
            mision2.setCategoria(donante.getCategoria());

            donante.setMisionActual(mision1);
            donante.setProgresoMisionActual(mision1.calcularProgreso(donante));

            if (donanteRequest.contactos() != null) {
                List<MedioDeContacto> contactos = donanteRequest.contactos().stream()
                    .map(c -> {
                        TipoDeContacto tipo = null;
                        if (c.tipo() != null) {
                            try {
                                tipo = TipoDeContacto.valueOf(c.tipo().toUpperCase());
                            } catch (IllegalArgumentException e) {
                                System.err.println("Tipo de contacto invalido: " + c.tipo());
                            }
                        }
                        return new MedioDeContacto(tipo, c.valor());
                    })
                    .toList();
                donante.setMedioContacto(new ArrayList<>(contactos));
            }
            this.donanteRepository.guardar(donante);
            System.out.println("Donante " + donante.getId() + " agregado de cero con mision inicial");
            return mapToResponse(donante);
        } catch (Exception ex) {
            System.err.println("Error en agregarDonante: " + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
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

    private DonanteResponse mapToResponse(Donante donante) {
        if (donante == null) {
            return null;
        }
        return new DonanteResponse(
            donante.getId(),
            donante.getDonaciones() != null ? donante.getDonaciones().stream().map(this::mapDonacion).toList() : List.of(),
            mapCategoria(donante.getCategoria()),
            donante.getInsignias(),
            donante.getMisionesCompletadas() != null ? donante.getMisionesCompletadas().stream().map(m -> new MisionResponse(m.getInsigniaOtorgada(), m.getFechaDeComplecion())).toList() : List.of(),
            mapMision(donante.getMisionActual()),
            donante.getCategoriasCompletadas() != null ? donante.getCategoriasCompletadas().stream().map(this::mapCategoriaCompletada).toList() : List.of(),
            donante.getProgresoMisionActual(),
            donante.getMedioContacto() != null ? donante.getMedioContacto().stream().map(this::mapMedioContacto).toList() : List.of(),
            donante.getFechaDelInicioMisionActual(),
            donante.getCantidadDeEntidadesQueAyudo()
        );
    }

    private DonacionDto mapDonacion(Donacion d) {
        if (d == null) return null;
        return new DonacionDto(
            d.getId(),
            d.getFecha(),
            d.getCantidadDeBien(),
            d.getCategoria(),
            d.getFechaDeRecepcion(),
            d.getIdDonante(),
            d.getFueRecibida(),
            d.getNombreDeLaEntidadQueRecibe()
        );
    }

    private CategoriaDonanteDto mapCategoria(CategoriaDonante c) {
        if (c == null) return null;
        return new CategoriaDonanteDto(c.getNombre(), c.getCantidadDeMisionesACompletar());
    }

    private MisionDto mapMision(Mision m) {
        if (m == null) return null;
        return new MisionDto(m.getNombre(), m.getInsignia());
    }

    private CategoriaCompletadaDto mapCategoriaCompletada(CategoriaCompletada cc) {
        if (cc == null) return null;
        return new CategoriaCompletadaDto(mapCategoria(cc.getCategoria()), cc.getFechaDeComplecion());
    }

    private MedioDeContactoDto mapMedioContacto(MedioDeContacto mc) {
        if (mc == null) return null;
        return new MedioDeContactoDto(mc.getTipo() != null ? mc.getTipo().name() : null, mc.getValor());
    }

}
