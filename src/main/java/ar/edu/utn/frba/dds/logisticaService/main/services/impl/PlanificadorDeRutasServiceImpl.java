package ar.edu.utn.frba.dds.logisticaService.main.services.impl;


import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.PollingRoutingResult;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.*;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.*;
import ar.edu.utn.frba.dds.logisticaService.main.services.PlanificadorDeRutasService;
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
            List<Delivery> deliveries = planificadorRutaRequest.getDeliveries();

            rutas.data().routes().forEach(route ->
            {
                List<Parada> paradas = new ArrayList<>();

                route.stops().forEach(stop -> {
                    Delivery deliveryActual = deliveries.stream().filter(d -> Objects.equals(d.deliveryCode(), stop.deliveryCode())).findFirst().get();
                    Entrega entrega = new Entrega(
                            null,
                            deliveryActual.address(),
                            deliveryActual.latitude(),
                            deliveryActual.longitude(),
                            false,
                            List.of(donacionRepository.findById(Long.parseLong(deliveryActual.deliveryCode())).get()),
                            List.of(new EstadoEntrega("Entrega creada", LocalDate.now(), TipoDeEstadoEntrega.EN_DEPOSITO))
                    );

                    Parada parada = new Parada(
                            null,
                            stop.stopNumber(),
                            stop.estimatedArrivalTime(),
                            entrega
                    );
                    paradas.add(parada);

                    entregaRepository.guardar(entrega);

                });

                Ruta ruta = new Ruta(
                        null,
                        route.totalDistanceKm(),
                        route.estimatedStartTime(),
                        route.estimatedEndTime(),
                        paradas,
                        List.of(new EstadoDeLaRuta(LocalDate.now(), TipoDeEstadoRuta.RUTA_ASIGNADA))
                );
                rutaRepository.guardar(ruta);
                camionRepository.findById(Long.parseLong(route.truckId())).ifPresent(c -> {
                    c.agregarRuta(ruta);
                    camionRepository.guardar(c);
                });
            });
            rutas.data().unassignedDeliveries().forEach(d -> {
                donacionRepository.findById(Long.parseLong(d.deliveryCode())).ifPresent(e -> {
                    e.setPedirRuta(true);
                    donacionRepository.guardar(e);
                });
            });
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

    @Override
    public void tratarPedidosNoRecibidos(){
        planificadorRutasRepository.findAll().forEach(p ->{

            System.out.println("pido estado de "+p.getRequestId());
            ResponseEntity<PollingRoutingResult> response = this.postApi(this.apiUrl + "/v1/plan-route/" + p.getRequestId(), null,PollingRoutingResult.class);
            PollingRoutingResult result = response.getBody();
            System.out.println("El estado es " + result.status());
            if(result.status().equals("COMPLETED")){
                this.procesarRutas(this.toDtoRoutingResult(result));
            }
            else if (result.status().equals("FAILED")){
                System.out.println("La planificacion de rutas fallo: " + result.error().message());
                p.getDeliveries().forEach(d->{
                    donacionRepository.findById(Long.parseLong( d.deliveryCode())).ifPresent(donacion ->{
                            donacion.setPedirRuta(true);
                            donacionRepository.guardar(donacion);
                    }
                    );
                });
                planificadorRutasRepository.eliminar(p.getRequestId());
            }

        });
    }

    private RoutingResult toDtoRoutingResult(PollingRoutingResult result) {
        return new RoutingResult(
                null,
                "routing-completed",
                result.request_id(),
                LocalDateTime.now(),
                result.result()
                );
    }

    @Override
    public void generarRutas() {
        List<Camion> camiones = camionRepository.findAll();
        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();

        RequestApiRutas requestApiRutas = this.toDtoApiRutas(camiones, entidadesBeneficiarias);

        String uri = this.apiUrl + "/v1/plan-route";
        this.postApi(uri, requestApiRutas,Void.class);

        donacionRepository.modificarTodos(donacion -> {if (!donacion.getRequierePesaje())
            donacion.setPedirRuta(false);
        });
        planificadorRutasRepository.guardar(new PlanificadorRutaRequest(requestApiRutas.requestId(), requestApiRutas.deliveries(), requestApiRutas.trucks()));


        System.out.println("Rutas pedidas");
    }

    private <T> ResponseEntity<T> postApi(String uri, RequestApiRutas request, Class<T> responseType){
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);
                System.out.println(uri);
                if (request !=null){ System.out.println(request.toString());}
                if(responseType != Void.class){
                    return restTemplate.exchange(
                            uri,
                            HttpMethod.GET,
                            new HttpEntity<>(headers),
                            responseType
                    );
                }
                else{
                    return restTemplate.postForEntity(uri, new HttpEntity<>(request, headers), responseType);
                }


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

    private RequestApiRutas toDtoApiRutas(List<Camion> camiones, List<EntidadBeneficiaria> entidadesBeneficiarias) {

        List<Delivery> deliveries = entidadesBeneficiarias
                .stream()
                .flatMap(e -> e.getDonacionesAsignadas()
                        .stream()
                        .filter(d -> !d.getRequierePesaje() && d.getPedirRuta() )
                        .map(d -> this.toDtoDelivery(d, e.getDireccion()))).toList();


        List<Truck> trucks = camiones.stream().map(this::toDtoTruck).toList();

        return new RequestApiRutas(
                UUID.randomUUID().toString(),
                new TimeWindow(
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(horarioComienzo, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")),
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(horarioFin, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))),
                new Warehouse (
                    warehouseLatitude,
                    warehouseLongitude,
                    warehouseAddress
                ),
                deliveries,
                trucks
        );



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
    private String generarHmacSha256(String payload, String secret) throws Exception {
        // Especificar el algoritmo
        String algoritmo = "HmacSHA256";

        // Configurar la clave secreta usando UTF-8
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algoritmo);
        Mac mac = Mac.getInstance(algoritmo);
        mac.init(secretKeySpec);

        // Generar los bytes del hash a partir del payload crudo en UTF-8
        byte[] hmacBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        // Convertir el array de bytes a una cadena Hexadecimal
        StringBuilder hexString = new StringBuilder();
        for (byte b : hmacBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }

        return hexString.toString();
    }
}
