package ar.edu.utn.frba.dds.logistica.main.services.impl;


import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.*;
import ar.edu.utn.frba.dds.logistica.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.DeliveryYDonaciones;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.*;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logistica.main.repositories.*;
import ar.edu.utn.frba.dds.logistica.main.services.PlanificadorDeRutasService;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;


import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class PlanificadorDeRutasServiceImpl implements PlanificadorDeRutasService {
    private final CamionRepository camionRepository;
    private final PlanificadorRutasRepository planificadorRutasRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonacionRepository donacionRepository;
    private final EntregaRepository entregaRepository;
    private final RutaRepository rutaRepository;
    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    private final String warehouseAddress;
    private final Double warehouseLatitude;
    private final Double warehouseLongitude;
    private final Integer horarioComienzo;
    private final Integer horarioFin;
    int intentosMaximos = 3;
    private final ReentrantLock lock = new ReentrantLock();
    @Setter
    int maximoPorLote = 100;
    public PlanificadorDeRutasServiceImpl(CamionRepository camionRepository, PlanificadorRutasRepository planificadorRutasRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository, DonacionRepository donacionRepository, EntregaRepository entregaRepository, RutaRepository rutaRepository, RestTemplate restTemplate, @Value("${rutasApi.url}") String apiUrl, @Value("${rutasApi.apiKey}") String apiKey, @Value("${rutasApi.clientSecret}") String clientSecret, @Value("${warehouse.address}") String warehouseAddress, @Value("${warehouse.latitude}") Double warehouseLatitude, @Value("${warehouse.longitude}") Double warehouseLongitude, @Value("${horario.comienzo}") Integer horarioComienzo, @Value("${horario.fin}") Integer horarioFin){
        this.planificadorRutasRepository = planificadorRutasRepository;
        this.camionRepository = camionRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donacionRepository = donacionRepository;
        this.entregaRepository = entregaRepository;
        this.rutaRepository = rutaRepository;
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.warehouseAddress = warehouseAddress;
        this.warehouseLatitude = warehouseLatitude;
        this.warehouseLongitude = warehouseLongitude;
        this.horarioComienzo = horarioComienzo;
        this.horarioFin = horarioFin;
    }
    @Override
    @Async
    public void procesarRutas(RoutingResult rutas){
        lock.lock();
        try {
            PlanificadorRutaRequest planificadorRutaRequest = planificadorRutasRepository.findById(rutas.request_id()).orElse(null);
            if (planificadorRutaRequest == null) {
                return;
            }
            List<DeliveryYDonaciones> deliveriesYDonaciones = planificadorRutaRequest
                    .getDeliveriesYDonaciones();

            /*
             este procesamiento se debe realizar en una capa de dominio que tendría que
                * Generar la ruta
                    * Generar las paradas de la ruta
                * Generar la entrega
             */

            // Este procesamiento es un metodo del gestor de rutas, devuelve una lista de paradas
            rutas.data().routes().forEach(route ->
            {
                List<Parada> paradas = new ArrayList<>();

                // Este es otro metodo, separado en dos, donde recibe la parada
                route.stops().forEach(stop -> {

                    // Crea la entrega, en base a las paradas, devuelve una lista de entegas
                    DeliveryYDonaciones deliveryActual = deliveriesYDonaciones.stream().filter(d -> Objects.equals(d.getDelivery().deliveryCode(), stop.deliveryCode())).findFirst().get();
                    Entrega entrega = crearEntrega(deliveryActual);

                    // Crea la parada
                    Parada parada = crearParada(stop, entrega);
                    paradas.add(parada);

                    // Esto lo debe orquestar el service, en base a una lista de entregas
                    entregaRepository.guardar(entrega);
                });

                // Esto lo debe devolver el gestorDeRutas
                Ruta ruta = crearRuta(route, paradas);
                // Esto lo orquesta el service
                rutaRepository.guardar(ruta);

                camionRepository.findById(Long.parseLong(route.truckId())).ifPresent(c -> {
                    c.agregarRuta(ruta);
                    camionRepository.guardar(c);
                });
            });

            // pasar a dominio, dejando que el service orqueste guardar cada una de los deliveries no asignados
            tratarNoAsignados(rutas.data().unassignedDeliveries(), deliveriesYDonaciones);

            planificadorRutasRepository.eliminar(rutas.request_id());

            System.out.println("Camiones despues de la generacion de rutas");
            camionRepository.findAll().forEach(System.out::println);
            System.out.println("Rutas despues de la generacion de rutas");
            rutaRepository.findAll().forEach(System.out::println);
        }
        finally {
            lock.unlock();
        }

    }

    private Entrega crearEntrega(DeliveryYDonaciones deliveryYDonaciones){
        String razonSocial = "Entidad Desconocida";
        if (deliveryYDonaciones.getDonaciones() != null && !deliveryYDonaciones.getDonaciones().isEmpty()) {
            Long entidadId = deliveryYDonaciones.getDonaciones().get(0).getEntidadId();
            if (entidadId != null) {
                razonSocial = entidadBeneficiariaRepository.findById(entidadId)
                        .map(EntidadBeneficiaria::getRazonSocial)
                        .orElse("Entidad Desconocida");
            }
        }
        return new Entrega(
                null,
                deliveryYDonaciones.getDelivery().address(),
                razonSocial,
                deliveryYDonaciones.getDelivery().latitude(),
                deliveryYDonaciones.getDelivery().longitude(),
                false,
                deliveryYDonaciones.getDonaciones(),
                new ArrayList<>());
    }

    private Parada crearParada(StopPlan stop, Entrega entrega){
        return new Parada(
                null,
                stop.stopNumber(),
                stop.estimatedArrivalTime(),
                entrega
        );
    }

    private Ruta crearRuta(RoutePlan route, List<Parada> paradas){
        return new Ruta(
                null,
                route.totalDistanceKm(),
                route.estimatedStartTime(),
                route.estimatedEndTime(),
                paradas,
                List.of(new EstadoDeLaRuta(LocalDate.now(), TipoDeEstadoRuta.RUTA_ASIGNADA))
        );
    }
    private void tratarNoAsignados(List<UnassignedDelivery> noAsignados, List<DeliveryYDonaciones> deliveriesYDonaciones){

        noAsignados.forEach(deliverySinAsignar -> {
            deliveriesYDonaciones.stream().filter(delivery-> Objects.equals(delivery.getDelivery().deliveryCode(), deliverySinAsignar.deliveryCode())).findFirst().ifPresent(
                    deliveryYDonaciones ->
                            pasarPedirRutaATrue(deliveryYDonaciones.getDonaciones())
            );
        });
    }
    @Override
    public void tratarPedidosNoRecibidos(){
        planificadorRutasRepository.findAll().forEach(p ->{

            System.out.println("pido estado de "+p.getRequestId());
            ResponseEntity<PollingRoutingResult> response = this.comunicarseConApi(this.apiUrl + "/v1/plan-route/" + p.getRequestId(), null,PollingRoutingResult.class, HttpMethod.GET);
            PollingRoutingResult result = response.getBody();
            System.out.println("El estado es " + result.status());
            if(result.status().equals("COMPLETED")){
                this.procesarRutas(this.toDtoRoutingResult(result, p.getRequestId()));
            }
            else if (result.status().equals("FAILED")){
                System.out.println("La planificacion de rutas fallo: " + result.error().message());
                p.getDeliveriesYDonaciones().forEach(d->{
                    pasarPedirRutaATrue(d.getDonaciones());
                });
                planificadorRutasRepository.eliminar(p.getRequestId());
            }

        });
    }
    private void pasarPedirRutaATrue(List<Donacion> donaciones){
        donaciones.forEach(donacion -> {
            donacion.setPedirRuta(true);
            donacionRepository.guardar(donacion);
        });
    }
    private RoutingResult toDtoRoutingResult(PollingRoutingResult result, String requestId) {
        return new RoutingResult(
                null,
                "routing-completed",
                requestId,
                LocalDateTime.now(),
                result.result()
                );
    }

    @Override
    public void generarRutas() {
        List<Camion> camiones = camionRepository.findAll();
        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();

        // Esto podría ser otra entidad de dominio gestorDeLotes
        List<PlanificadorRutaRequest> requestsApiRutas = this.generarLotes(camiones, entidadesBeneficiarias);

        // Esto, como dijo Facu, debe ser un adapter
        String uri = this.apiUrl + "/v1/plan-route";
        requestsApiRutas.forEach(planificadorRutaRequest->{
            this.comunicarseConApi(uri, new RequestApiRutas(
                    planificadorRutaRequest.getRequestId(),
                    new TimeWindow(
                            LocalDateTime.of(LocalDate.now(), LocalTime.of(horarioComienzo, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")),
                            LocalDateTime.of(LocalDate.now(), LocalTime.of(horarioFin, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))),
                    new Warehouse (
                            warehouseLatitude,
                            warehouseLongitude,
                            warehouseAddress
                    ),
                    planificadorRutaRequest.getDeliveriesYDonaciones().stream().map(DeliveryYDonaciones::getDelivery).toList(),
                    planificadorRutaRequest.getTrucks()
            ),Void.class, HttpMethod.POST);
            planificadorRutasRepository.guardar(planificadorRutaRequest);
        });

        // Revisar esto?
        donacionRepository.modificarTodos(donacion -> {if (!donacion.getRequierePesaje())
            donacion.setPedirRuta(false);
        });

        System.out.println("Rutas pedidas");
    }


    private <T> ResponseEntity<T> comunicarseConApi(String uri, RequestApiRutas request, Class<T> responseType, HttpMethod metodo){
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);
                System.out.println(uri);

                return restTemplate.exchange(
                        uri,
                        metodo,
                        new HttpEntity<>(request,headers),
                        responseType
                );
            } catch (HttpServerErrorException e) {
                intentosActuales++;
                if (intentosActuales == intentosMaximos) { throw e; }
                try {
                    Thread.sleep(tiempoDeEspera);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Hilo interrumpido durante el reintento", ie);
                }
                tiempoDeEspera *= 2;
            } catch (HttpClientErrorException e) {
                // En caso de ser un error de cliente (4xx), relanzamos
                throw e;
            } catch (RuntimeException e) {
                System.err.println("Error de comunicación con Api de rutas: " + e.getMessage());
                throw e;
            }
            catch (Exception e) {
                System.out.println("Error al generar la firma: " + e.getMessage());
                throw new RuntimeException("Error inesperado en postApi", e);
            }

        }
        return null;
    }

private List<PlanificadorRutaRequest> generarLotes(List<Camion> camiones, List<EntidadBeneficiaria> entidadesBeneficiarias) {
    List<PlanificadorRutaRequest> requests = new ArrayList<>();
    List<Truck> trucks = camiones.stream().map(this::toDtoTruck).toList();
    List<DeliveryYDonaciones> deliveries = new ArrayList<>();
    for(EntidadBeneficiaria entidad : entidadesBeneficiarias){
        double peso = 0;
        double volumen = 0;
        List<Donacion> donacionesParaDelivery = new ArrayList<>();
        for (Donacion donacion:entidad.getDonacionesAsignadas().stream().filter(d->d.getPedirRuta() &&!d.getRequierePesaje()).toList()){
            double finalPeso = peso;
            double finalVolumen = volumen;
            if (camiones.stream().anyMatch(c ->
                    c.getCapacidadEnKg()>= finalPeso + donacion.getPesoKg()
                            && c.getVolumen() >= finalVolumen + donacion.getVolumen())) {
                donacionesParaDelivery.add(donacion);
                peso += donacion.getPesoKg();
                volumen += donacion.getVolumen();
            }
            else{
                if(!donacionesParaDelivery.isEmpty()){
                    deliveries.add(new DeliveryYDonaciones(
                            toDtoDelivery(entidad, donacionesParaDelivery),
                            donacionesParaDelivery) );
                }
                donacionesParaDelivery = new ArrayList<>();
                donacionesParaDelivery.add(donacion);
                peso = donacion.getPesoKg();
                volumen = donacion.getVolumen();
            }
        }
        if(!donacionesParaDelivery.isEmpty()){
            deliveries.add(new DeliveryYDonaciones(
                    toDtoDelivery(entidad, donacionesParaDelivery),
                    donacionesParaDelivery) );
        }

    }

    int deliveryActual = 0;
    while(deliveryActual < deliveries.size()){
        int espacioRestante = deliveries.size() - deliveryActual;
        int siguienteCorte = Math.min(maximoPorLote, espacioRestante);
        requests.add(new PlanificadorRutaRequest(
                UUID.randomUUID().toString(),
                deliveries.subList(deliveryActual, deliveryActual+siguienteCorte),
                trucks
        ));
        deliveryActual +=siguienteCorte;
    }
    return requests;
}

    private Delivery crearDeliveryDtoParaDonaciones(EntidadBeneficiaria entidad, List<Donacion> donaciones) {
        double pesoTotal = donaciones.stream().mapToDouble(Donacion::getPesoKg).sum();
        double volumenTotal = donaciones.stream().mapToDouble(Donacion::getVolumen).sum();
        String direccionFormateada = entidad.getDireccion().getCalle() + " " +
                entidad.getDireccion().getAltura() + ", " +
                entidad.getDireccion().getCiudad().getNombre();

        return new Delivery(
                entidad.getId().toString(),
                entidad.getDireccion().getLatitud(),
                entidad.getDireccion().getLongitud(),
                direccionFormateada,
                pesoTotal,
                volumenTotal
        );
    }
    private Truck toDtoTruck(Camion camion) {
        return new Truck(
                camion.getId().toString(),
                camion.getCapacidadEnKg(),
                camion.getVolumen()
        );
    }

    private Delivery toDtoDelivery(EntidadBeneficiaria entidad, List<Donacion> donaciones) {
        String deliveryCode;
        if (donaciones.isEmpty()){
            deliveryCode = entidad.getId().toString();
        }
        else{
            deliveryCode = entidad.getId().toString() + donaciones.getFirst().getId();
        }
    return new Delivery(
                deliveryCode,
                entidad.getDireccion().getLatitud(),
                entidad.getDireccion().getLongitud(),
                entidad.getDireccion().getCalle()+ " " + entidad.getDireccion().getAltura() + ", " + entidad.getDireccion().getCiudad().getNombre(),
                donaciones.stream().mapToDouble(Donacion::getPesoKg).sum(),
                donaciones.stream().mapToDouble(Donacion::getVolumen).sum()
                );
    }

}

