package ar.edu.utn.frba.dds.logisticaService.main.services.impl;

import ar.edu.utn.frba.dds.donacionesService.main.exceptions.BusinessException;
import ar.edu.utn.frba.dds.donacionesService.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.donacion.DonacionAsignadaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.donacion.PesajeDonacionRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logisticaService.main.services.RecepcionDonacionService;
import org.springframework.stereotype.Service;

@Service
public class RecepcionDonacionServiceImpl implements RecepcionDonacionService {
    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadRepository;

    public RecepcionDonacionServiceImpl(DonacionRepository donacionRepository, EntidadBeneficiariaRepository entidadRepository) {
        this.donacionRepository = donacionRepository;
        this.entidadRepository = entidadRepository;
    }

    @Override
    public void procesarAsignacion(DonacionAsignadaRequest request) {
        //nos aseguramos que la entidad exista en logistica 
        EntidadBeneficiaria entidad = entidadRepository.findById(request.getEntidadId())
                .orElseGet(() -> {
                    EntidadBeneficiaria nueva = new EntidadBeneficiaria();
                    nueva.setId(request.getEntidadId());
                    nueva.setRazonSocial(request.getRazonSocialEntidad());

                    Double lat = request.getLatitudDestino() != null ? request.getLatitudDestino() : 0.0;
                    Double lon = request.getLongitudDestino() != null ? request.getLongitudDestino() : 0.0;

                    nueva.setDireccion(new Direccion(request.getDireccionEntidad(), 0, null, lat, lon));
                    return nueva;
                });

        //creamos la donacion en el contexto de logistica
        Donacion donacion = new Donacion();
        donacion.setId(request.getDonacionId());
        donacion.setDonanteId(request.getDonanteId());
        donacion.setSubcategoria(request.getSubcategoria());
        donacion.setCantidad(request.getCantidad());
        donacion.setFechaVencimiento(request.getFechaVencimiento());
        donacion.setEntidadId(request.getEntidadId());
        donacion.setRequierePesaje(true);

        donacion.setPesoKg(0.0); 
        donacion.setVolumen(0.0);

        //persistimos
        donacionRepository.guardar(donacion);
        entidad.agregarDonacionAsignada(donacion);
        entidadRepository.guardar(entidad);

        System.out.println("Logistica: Donacion " + donacion.getId() + " encolada para la entidad " + entidad.getRazonSocial());
    }

    @Override
    public DonacionResponse cargarPesaje(PesajeDonacionRequest request, Long id){
      Donacion donacion = donacionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Donacion no encontrada con ID: " + id));

      if (!donacion.getRequierePesaje()) {
          throw new BusinessException("La donacion ya fue pesada o no requiere intervencion de operario.");
      }

      donacion.setPesoKg(request.peso());
      donacion.setVolumen(request.volumen());
      donacion.setRequierePesaje(false);

      donacionRepository.guardar(donacion);

      return this.donacionResponse(donacion);
    }

  private DonacionResponse donacionResponse(Donacion donacion) {
      return new DonacionResponse(donacion.getId(), donacion.getSubcategoria(), donacion.getPesoKg(), donacion.getVolumen());
  }
}
