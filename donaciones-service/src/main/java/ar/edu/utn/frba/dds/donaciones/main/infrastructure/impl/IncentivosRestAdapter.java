package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.ActualizarDonacionIncentivos;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.incentivos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.incentivos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

@Component
public class IncentivosRestAdapter implements IncentivosClient {

    private final RestTemplate restTemplate;
    private final String incentivosServiceUri;
    int intentosMaximos = 3;

    public IncentivosRestAdapter(RestTemplate restTemplate, @Value("${services.incentivos.url}") String incentivosServiceUri) {
        this.restTemplate = restTemplate;
        this.incentivosServiceUri = incentivosServiceUri;
    }

    @Override
    public void agregarDonacion(Long idDonacion,Long idDonante, Double cantidadBienes, String nombreSubcategoria, String nombreCategoria, LocalDate fecha, Long idEntidadBeneficiaria) {
        String crearDonantePath = "/donacion";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000; // en ms, equivalente a un seg
        while (intentosActuales < intentosMaximos) {
            try {
                CrearDonacionRequest donacion = new CrearDonacionRequest(idDonacion, idDonante, fecha, cantidadBienes, nombreSubcategoria, nombreCategoria, idEntidadBeneficiaria);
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
        
        List<CrearDonanteRequest.MedioDeContactoRequest> contactosList = List.of();
        if (donante.contactos() != null) {
            contactosList = donante.contactos().stream()
                .map(c -> new CrearDonanteRequest.MedioDeContactoRequest(
                    c.getTipoDeContacto() != null ? c.getTipoDeContacto().name() : null,
                    c.getValorDelContacto()
                ))
                .toList();
        }
        
        CrearDonanteRequest donanteDto = new CrearDonanteRequest(donante.id(), contactosList);
        System.out.println("IncentivosRestAdapter.agregarDonante: enviando POST a " + uri + " con body: id=" + donanteDto.id() + ", contactos=" + donanteDto.contactos());
        while (intentosActuales < intentosMaximos) {
            try {
                restTemplate.postForEntity(uri, donanteDto, Void.class);
                System.out.println("IncentivosRestAdapter.agregarDonante: exitoso para id " + donante.id());
                break;
            } catch (HttpServerErrorException e) {
                System.err.println("IncentivosRestAdapter: error 500. ResponseBody: " + e.getResponseBodyAsString());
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
                System.err.println("IncentivosRestAdapter: error 4xx. ResponseBody: " + e.getResponseBodyAsString());
                throw e;
            } catch (RuntimeException e) {
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                e.printStackTrace();
                break; // Evitamos que la app muera por falta de conexión externa
            }
        }
    }
}
