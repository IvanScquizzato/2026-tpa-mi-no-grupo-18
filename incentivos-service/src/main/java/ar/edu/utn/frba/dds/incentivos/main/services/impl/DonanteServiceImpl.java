package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CategoriaCompletadaDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CategoriaDonanteDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.DonacionDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.DonanteResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MedioDeContactoDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MisionDto;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MisionResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.ProgresoMisionDto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.MedioDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.TipoDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.DonanteObserverFactory;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.MisionService;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DonanteServiceImpl implements DonanteService {
    private final DonanteRepository donanteRepository;
    private final DonanteObserverFactory observerFactory;
    private final MisionService misionService;

    public DonanteServiceImpl(DonanteRepository donanteRepository, DonanteObserverFactory observerFactory, MisionService misionService) {
        this.donanteRepository = donanteRepository;
        this.observerFactory = observerFactory;
        this.misionService = misionService;
    }

    @Override
    @Transactional
    public DonanteResponse agregarDonante(CrearDonanteRequest donanteRequest) {
        try {
            Optional<Donante> existing = this.donanteRepository.findByIdDonanteDonacionesService(donanteRequest.id())
                    .or(() -> this.donanteRepository.findById(donanteRequest.id()));

            if (existing.isEmpty() && donanteRequest.idUsuarioAuth() != null) {
                existing = this.donanteRepository.findByIdUsuarioAuth(donanteRequest.idUsuarioAuth());
            }

            if(existing.isPresent()){
                Donante donanteExistente = existing.get();
                donanteExistente.setIdDonanteDonacionesService(donanteRequest.id());
                donanteExistente.setIdUsuarioAuth(donanteRequest.idUsuarioAuth());
                if (donanteRequest.nombreUsuario() != null) {
                    donanteExistente.setNombreUsuario(donanteRequest.nombreUsuario());
                }
                this.donanteRepository.save(donanteExistente);
                return mapToResponse(donanteExistente);
            }

            List<MedioDeContacto> contactos = null;
            if (donanteRequest.contactos() != null) {
                contactos = donanteRequest.contactos().stream()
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
            }

            Donante donante = new Donante(
                observerFactory,
                donanteRequest.id(),
                misionService.obtenerPrimeraMision().orElse(null),
                contactos,
                donanteRequest.nombreUsuario(),
                donanteRequest.idUsuarioAuth()
            );

            this.donanteRepository.save(donante);
            return mapToResponse(donante);
        } catch (Exception ex) {
            System.err.println("Error en agregarDonante: " + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    @Override
    public Optional<Donante> findById(Long id) {
        if (id == null) return Optional.empty();
        return this.donanteRepository.findByIdDonanteDonacionesService(id);
    }

    @Override
    public Optional<Donante> findByIdDonanteDonacionesService(Long idDonanteDonacionesService) {
        return this.donanteRepository.findByIdDonanteDonacionesService(idDonanteDonacionesService);
    }

    @Override
    public Boolean validarUsuarioDeDonante(Long idDonante, Long idUsuarioAuth) {
        Donante donante = buscarPorCualquierId(idDonante)
            .orElseThrow(() -> {
                System.out.println("[Incentivos-DonanteService] No existe donante en incentivos para idDonante=" + idDonante + " (idUsuarioAuth=" + idUsuarioAuth + ")");
                return new ResourceNotFoundException("No existe donante con ese id");
            });
        boolean valido = idUsuarioAuth != null && Objects.equals(donante.getIdUsuarioAuth(), idUsuarioAuth);
        if (!valido) {
            System.out.println("[Incentivos-DonanteService] Fallo validarUsuarioDeDonante: idDonanteSolicitado=" + idDonante
                + " | donanteEncontrado.id=" + donante.getId()
                + " | donanteEncontrado.idDonanteDonacionesService=" + donante.getIdDonanteDonacionesService()
                + " | donanteEncontrado.idUsuarioAuth=" + donante.getIdUsuarioAuth()
                + " | jwt.idUsuarioAuth=" + idUsuarioAuth);
        }
        return valido;
    }

    @Override
    public Optional<Donante> buscarPorCualquierId(Long id) {
        return findById(id);
    }

    @Override
    @Transactional
    public Donante guardarDonante(Donante donante) {
        this.donanteRepository.save(donante);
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
            donante.getIdDonanteDonacionesService(),
            donante.getDonaciones() != null ? donante.getDonaciones().stream().map(this::mapDonacion).toList() : List.of(),
            mapCategoria(donante.getCategoria()),
            donante.getInsignias().stream().map(this::mapInsignia).toList(),
            donante.getMisionesCompletadas() != null ? donante.getMisionesCompletadas().stream().map(MisionResponse::from).toList() : List.of(),
            mapMision(donante.getMisionActual()),
            donante.getCategoriasCompletadas() != null ? donante.getCategoriasCompletadas().stream().map(this::mapCategoriaCompletada).toList() : List.of(),
            mapProgresoMision(donante.getProgresoMisionActual()),
            donante.getMedioContacto() != null ? donante.getMedioContacto().stream().map(this::mapMedioContacto).toList() : List.of(),
            donante.getFechaDelInicioMisionActual(),
            donante.getTotalEntidadesBeneficiariasQueRecibieron()
        );
    }

    private DonacionDto mapDonacion(Donacion d) {
        if (d == null) return null;
        return new DonacionDto(
                d.getId(),
                d.getFechaDeCreacion(),
                d.getCantidadDeBien(),
                d.getCategoria(),
                d.getFechaDeRecepcion(),
                d.getFueRecibida(),
                d.getEntidadBeneficiariaId()
        );
    }

    private CategoriaDonanteDto mapCategoria(CategoriaDonante c) {
        if (c == null) return null;
        return new CategoriaDonanteDto(c.getNombre(), c.getCantidadDeMisionesACompletar());
    }

    private MisionDto mapMision(Mision m) {
        if (m == null) return null;
        return new MisionDto(m.getNombre(), m.getInsignia() != null ? InsigniaResponse.from(m.getInsignia()) : null);
    }

    private CategoriaCompletadaDto mapCategoriaCompletada(CategoriaCompletada cc) {
        if (cc == null) return null;
        return new CategoriaCompletadaDto(mapCategoria(cc.getCategoria()), cc.getFechaDeComplecion());
    }

    private MedioDeContactoDto mapMedioContacto(MedioDeContacto mc) {
        if (mc == null) return null;
        return new MedioDeContactoDto(mc.getTipo() != null ? mc.getTipo().name() : null, mc.getValor());
    }

    private InsigniaResponse mapInsignia(Insignia insignia) {
        if (insignia == null) return null;
        return new InsigniaResponse(insignia.getDescripcion());
    }

    private ProgresoMisionDto mapProgresoMision(ProgresoMision progresoMision) {
        if (progresoMision == null) return null;
        return new ProgresoMisionDto(progresoMision.getProgreso(), progresoMision.getCantidadActual(), progresoMision.getCantidadObjetivo());
    }

}
