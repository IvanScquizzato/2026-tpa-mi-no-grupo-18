package ar.edu.utn.frba.dds.donaciones.main.events;

import ar.edu.utn.frba.dds.donaciones.main.events.dtos.EntregaEventDto;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDtoSalida;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Juridica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

@Component
public class EntregaEventListener {

    private static final Logger log = LoggerFactory.getLogger(EntregaEventListener.class);
    private final DonacionService donacionService;
    private final DonanteService donanteService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public EntregaEventListener(DonacionService donacionService, DonanteService donanteService, EntidadBeneficiariaService entidadBeneficiariaService) {
        this.donacionService = donacionService;
        this.donanteService = donanteService;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @RabbitListener(queues = "${donatrack.events.queues.entrega-exito}")
    public void onEntregaExitosa(EntregaEventDto event) {
        log.info("Procesando entrega exitosa");
        donacionService.notificarDonanteEntidadBeneficiaria(convertirDtoSalida(event));
    }

    @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria}")
    public void onEntregaNoSatisfactoria(EntregaEventDto event) {
        log.info("Procesando entrega no satisfactoria");
        donacionService.notificarEntregaFallida(convertirDtoSalida(event));
    }

    private List<InicioRutaEventDtoSalida> convertirDtoSalida(EntregaEventDto event) {
        return Stream.concat(
                event.mensajeDonantes().stream().map(
                        mensajeDonanteDto -> {
                            Donante donante = donanteService.obtenerDonante(mensajeDonanteDto.donanteId());
                            MedioDeContacto contacto = donacionService.recuperarMedioContactoDonante(mensajeDonanteDto.donanteId());
                            Long idAuth = donante != null ? donante.getIdUsuarioAuth() : null;
                            String nombre = (donante instanceof Humana h) ? h.getNombre() + " " + h.getApellido() : (donante instanceof Juridica j ? j.getRazonSocial() : "Donante");
                            String tipo = (donante instanceof Juridica) ? "PERSONA_JURIDICA" : "PERSONA_FISICA";
                            return new InicioRutaEventDtoSalida(contacto, mensajeDonanteDto.mensaje(), idAuth, tipo, nombre);
                        }
                ),
                event.mensajeEntidadesBeneficiarias().stream().map(
                        mensajeEntidadBeneficiariaDto -> {
                            EntidadBeneficiaria ent = entidadBeneficiariaService.findByRazonSocial(mensajeEntidadBeneficiariaDto.razonSocial());
                            MedioDeContacto contacto = donacionService.recuperarMedioContactoEntidadBeneficiaria(mensajeEntidadBeneficiariaDto.razonSocial());
                            Long idAuth = ent != null ? ent.getIdUsuarioAuth() : null;
                            return new InicioRutaEventDtoSalida(contacto, mensajeEntidadBeneficiariaDto.mensaje(), idAuth, "ENTIDAD", mensajeEntidadBeneficiariaDto.razonSocial());
                        }
                )
        ).toList();
    }
}
