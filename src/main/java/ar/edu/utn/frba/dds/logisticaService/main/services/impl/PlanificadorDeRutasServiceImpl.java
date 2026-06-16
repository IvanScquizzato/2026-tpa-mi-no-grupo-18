package ar.edu.utn.frba.dds.logisticaService.main.services.impl;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Delivery;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.RequestApiRutas;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.TimeWindow;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Truck;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logisticaService.main.services.PlanificadorDeRutasService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PlanificadorDeRutasServiceImpl implements PlanificadorDeRutasService {
    private final CamionRepository camionRepository;
    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    PlanificadorDeRutasServiceImpl(CamionRepository camionRepository, DonacionRepository donacionRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository){
        this.donacionRepository=donacionRepository;
        this.camionRepository = camionRepository;

        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    @Override
    public void generarRutas() {
        List<Camion> camiones = camionRepository.findAll();
        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();

        RequestApiRutas requestApiRutas = this.toDtoApiRutas(camiones, entidadesBeneficiarias);
    }

    private RequestApiRutas toDtoApiRutas(List<Camion> camiones, List<EntidadBeneficiaria> entidadesBeneficiarias) {
        /*
        List<Delivery> deliveries = entidadesBeneficiarias
                .stream()
                .flatMap(e -> e.getDonacionesAsignadas()
                        .stream()
                        .filter(d -> !d.getRequierePesaje())
                        .map(d -> this.toDtoDelivery(d, e.getDireccion()))).toList();
        List<Truck> trucks = camiones.stream().map(this::toDtoTruck).toList();
        return new RequestApiRutas(
                "e",
                new TimeWindow(
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")),
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))),


        );
*/
        return null;
    }

    private Truck toDtoTruck(Camion camion) {
        return new Truck(
                camion.getId().toString(),
                camion.getCapacidadEnKg(),
                camion.getVolumen()
        );
    }

    private Delivery toDtoDelivery(Donacion donacion, Direccion direccion) {
        return new Delivery(
                donacion.getId().toString(),
                direccion.getLatitud(),
                direccion.getLongitud(),
                direccion.getCalle()+ " " + direccion.getAltura() + ", " + direccion.getCiudad(),
                donacion.getPesoKg(),
                donacion.getVolumen()
                );
    }
}
