package ar.edu.utn.frba.dds.donaciones.main.events;

import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDto;
import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDtoSalida;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Juridica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InicioRutaListener {

    private static final Logger log = LoggerFactory.getLogger(InicioRutaListener.class);
    private final DonacionService donacionService;
    private final DonanteService donanteService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public InicioRutaListener(DonacionService donacionService, DonanteService donanteService, EntidadBeneficiariaService entidadBeneficiariaService) {
        this.donacionService = donacionService;
        this.donanteService = donanteService;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @RabbitListener(queues = "${donatrack.events.queues.inicio-ruta}")
    public void onInicioRuta(InicioRutaEventDto event) {
        int cantDonantes = event.mensajeDonantes() != null ? event.mensajeDonantes().size() : 0;
        int cantEntidades = event.mensajeEntidadesBeneficiarias() != null ? event.mensajeEntidadesBeneficiarias().size() : 0;
        log.info("[Flujo 5] [RabbitMQ] Evento InicioRuta recibido en donaciones-service: rutaId={}, donantes={}, entidades={}.",
                event.rutaId(), cantDonantes, cantEntidades);
        try {
            List<InicioRutaEventDtoSalida> dtoSalida = convertirDtoSalida(event);
            log.debug("[Flujo 5] Contactos resueltos para rutaId={}: {} notificaciones listas para enviar.",
                    event.rutaId(), dtoSalida.size());
            donacionService.notificarInicioRuta(dtoSalida);
        } catch (Exception e) {
            log.error("[Flujo 5] Error al procesar evento InicioRuta para rutaId={}: {}",
                    event.rutaId(), e.getMessage(), e);
            throw e;
        }
    }

    public List<InicioRutaEventDtoSalida> convertirDtoSalida(InicioRutaEventDto event) {
        return Stream.concat(
                event.mensajeDonantes().stream().map(
                        mensajeDonanteDto -> {
                            Donante donante = donanteService.obtenerDonante(mensajeDonanteDto.donanteId());
                            MedioDeContacto contacto = donacionService.recuperarMedioContactoDonante(mensajeDonanteDto.donanteId());
                            Long idAuth = donante != null ? donante.getIdUsuarioAuth() : null;
                            String nombre = (donante instanceof Humana h) ? h.getNombre() + " " + h.getApellido() : (donante instanceof Juridica j ? j.getRazonSocial() : "Donante");
                            String tipo = (donante instanceof Juridica) ? "PERSONA_JURIDICA" : "PERSONA_FISICA";
                            return new InicioRutaEventDtoSalida(contacto, mensajeDonanteDto.mensaje(), idAuth, tipo, nombre, event.rutaId());
                        }
                ),
                event.mensajeEntidadesBeneficiarias().stream().map(
                        mensajeEntidadBeneficiariaDto -> {
                            EntidadBeneficiaria ent = entidadBeneficiariaService.findByRazonSocial(mensajeEntidadBeneficiariaDto.razonSocial());
                            MedioDeContacto contacto = donacionService.recuperarMedioContactoEntidadBeneficiaria(mensajeEntidadBeneficiariaDto.razonSocial());
                            Long idAuth = ent != null ? ent.getIdUsuarioAuth() : null;
                            return new InicioRutaEventDtoSalida(contacto, mensajeEntidadBeneficiariaDto.mensaje(), idAuth, "ENTIDAD", mensajeEntidadBeneficiariaDto.razonSocial(), event.rutaId());
                        }
                )
        ).toList();
    }
}
