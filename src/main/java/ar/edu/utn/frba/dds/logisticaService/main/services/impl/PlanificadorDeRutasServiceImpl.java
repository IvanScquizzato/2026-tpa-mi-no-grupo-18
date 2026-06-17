package ar.edu.utn.frba.dds.logisticaService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.*;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.PlanificadorRutasRepository;
import ar.edu.utn.frba.dds.logisticaService.main.services.PlanificadorDeRutasService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PlanificadorDeRutasServiceImpl implements PlanificadorDeRutasService {
    private final CamionRepository camionRepository;
    private final PlanificadorRutasRepository planificadorRutasRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    int intentosMaximos = 3;

    PlanificadorDeRutasServiceImpl(CamionRepository camionRepository, PlanificadorRutasRepository planificadorRutasRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository, RestTemplate restTemplate, @Value("${rutasApi.url}") String apiUrl, @Value("${rutasApi.apiKey}") String apiKey){
        this.planificadorRutasRepository = planificadorRutasRepository;
        this.camionRepository = camionRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
    }
    @Override
    @Async
    public void procesarRutas(RoutingResult rutas){
        planificadorRutasRepository.eliminar(Long.parseLong( rutas.request_id()));
    }

    @Override
    public void generarRutas() {
        List<Camion> camiones = camionRepository.findAll();
        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll();

        RequestApiRutas requestApiRutas = this.toDtoApiRutas(camiones, entidadesBeneficiarias);


        String uri = this.apiUrl + "/v1/plan-route";
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                restTemplate.postForEntity(uri, new HttpEntity<>(requestApiRutas, headers), Void.class);
                break;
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
                break; // Evitamos que la app muera por falta de conexión externa
            }
            catch (Exception e) {
                System.out.println("Error al generar la firma: " + e.getMessage());
            }
        }
    }

    private RequestApiRutas toDtoApiRutas(List<Camion> camiones, List<EntidadBeneficiaria> entidadesBeneficiarias) {

        List<Delivery> deliveries = entidadesBeneficiarias
                .stream()
                .flatMap(e -> e.getDonacionesAsignadas()
                        .stream()
                        .filter(d -> !d.getRequierePesaje())
                        .map(d -> this.toDtoDelivery(d, e.getDireccion()))).toList();

        List<Truck> trucks = camiones.stream().map(this::toDtoTruck).toList();

        Long id = planificadorRutasRepository.guardar(new PlanificadorRutaRequest(null, deliveries, trucks));

        return new RequestApiRutas(
                id.toString(),
                new TimeWindow(
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")),
                        LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 0, 0)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))),
                new Warehouse (
                    -34.3556,
                    -58.42015,
                    "Av. Corrientes 1234, CABA"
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
