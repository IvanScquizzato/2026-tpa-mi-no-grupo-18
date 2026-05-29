package ar.edu.utn.frba.dds.donacionesService.main.infrastructure.impl;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.ActualizarDonacionIncentivos;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donacionesService.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonanteRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Component
public class IncentivosRestAdapter implements IncentivosClient {

    private final RestTemplate restTemplate;
    private final String incentivosServiceUri;
    int intentosMaximos = 3;


    private final String incetivosPort;
    public IncentivosRestAdapter(RestTemplate restTemplate, @Value("${incentivos-port}") String incetivosPort) {
        this.restTemplate = restTemplate;
        this.incetivosPort = incetivosPort;
        this.incentivosServiceUri = "http://localhost:" + this.incetivosPort +"/incentivos-service";
    }

    @Override
    public void agregarDonacion(Long idDonacion,Long idDonante, Double cantidadBienes, String nombreSubcategoria, String nombreCategoria, LocalDate fecha, Long idEntidadBeneficiaria) {
        String crearDonantePath = "/donacion";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {
                CrearDonacionRequest donacion = new CrearDonacionRequest(idDonacion,idDonante, fecha, cantidadBienes, nombreSubcategoria, nombreCategoria, idEntidadBeneficiaria);
                restTemplate.postForEntity(uri, donacion, Void.class);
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
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break; // Evitamos que la app muera por falta de conexión externa
            }
        }
    }

    @Override
    public void actualizarDonacion(Long idDonacion, String razonSocialEntidadBeneficiaria) {
        String crearDonantePath = "/donacion";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {
                ActualizarDonacionIncentivos donacion = new ActualizarDonacionIncentivos(idDonacion, razonSocialEntidadBeneficiaria);
                restTemplate.put(uri, donacion);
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
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break; // Evitamos que la app muera por falta de conexión externa
            }
        }
    }

    @Override
    public void agregarDonante(DonanteResponse donante) {
        String crearDonantePath = "/donante";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        CrearDonanteRequest donanteDto = new CrearDonanteRequest(donante.id());
        while (intentosActuales < intentosMaximos) {
            try {
                restTemplate.postForEntity(uri, donanteDto, Void.class);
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
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break; // Evitamos que la app muera por falta de conexión externa
            }
        }
    }
}
