package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.ActualizarDonacionIncentivos;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.incentivos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.incentivos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

@Component
public class IncentivosRestAdapter implements IncentivosClient, IncentivosAdapter {

    private final RestTemplate restTemplate;
    private final String incentivosServiceUri;
    int intentosMaximos = 3;

    public IncentivosRestAdapter(RestTemplate restTemplate, @Value("${services.incentivos.url}") String incentivosServiceUri) {
        this.restTemplate = restTemplate;
        this.incentivosServiceUri = incentivosServiceUri;
    }

    @Override
    public void donacionAsignada(Long id, String razonSocial) {
        this.actualizarDonacion(id, razonSocial);
    }

    @Override
    public void agregarDonacion(Long idDonacion, Long idDonante, Double cantidadBienes, String nombreSubcategoria, String nombreCategoria, LocalDate fecha, Long idEntidadBeneficiaria) {
        String crearDonantePath = "/donacion";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000;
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
                throw e;
            } catch (RuntimeException e) {
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break;
            }
        }
    }

    @Override
    public void actualizarDonacion(Long idDonacion, String razonSocialEntidadBeneficiaria) {
        String crearDonantePath = "/donacion";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000;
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
                throw e;
            } catch (RuntimeException e) {
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break;
            }
        }
    }

    @Override
    public void agregarDonante(DonanteResponse donante) {
        String crearDonantePath = "/donante";
        String uri = this.incentivosServiceUri + crearDonantePath;
        int intentosActuales = 0;
        long tiempoDeEspera = 1000;
        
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
                throw e;
            } catch (RuntimeException e) {
                System.err.println("Error de comunicación con Incentivos Service: " + e.getMessage());
                break;
            }
        }
    }
}
