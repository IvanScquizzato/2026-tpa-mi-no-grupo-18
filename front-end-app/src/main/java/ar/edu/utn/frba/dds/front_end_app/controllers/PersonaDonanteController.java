package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.notificaciones.NotificacionDto;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones.NotificacionesApiService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;



@RequestMapping("/personaDonante")
@Controller
public class PersonaDonanteController {

  private static final Logger log = LoggerFactory.getLogger(PersonaDonanteController.class);
  private final DonanteApiService donanteApiService;
  private final NotificacionesApiService notificacionesApiService;

  public PersonaDonanteController(DonanteApiService donanteApiService, NotificacionesApiService notificacionesApiService) {
    this.donanteApiService = donanteApiService;
    this.notificacionesApiService = notificacionesApiService;
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaDonante/misDonaciones";
  }

  @GetMapping("/misDonaciones")
  public String misDonaciones(HttpSession session, Model model) {
    model.addAttribute("titulo", "Mis donaciones");
    model.addAttribute("vistaActual", "misDonaciones");

    Long idUsuarioAuth = (Long) session.getAttribute("idUsuarioAuth");
    log.info("Accediendo a misDonaciones con idUsuarioAuth: {}", idUsuarioAuth);

    if (idUsuarioAuth != null) {
      DonanteDto donante = donanteApiService.obtenerPorIdUsuarioAuth(idUsuarioAuth);
      model.addAttribute("donante", donante);
      model.addAttribute("idUsuarioAuth", idUsuarioAuth);
    }

    return "personaDonante/misDonaciones";
  }
  @GetMapping("/entidadesBeneficiarias")
  public String entidadesBeneficiarias(Model model) {
    model.addAttribute("titulo", "Entidades beneficiarias");
    model.addAttribute("vistaActual", "entidadesBeneficiarias");
    return "personaDonante/entidadesBeneficiarias";
  }
  @GetMapping("/incentivos")
  public String incentivos(Model model) {
    model.addAttribute("titulo", "Incentivos");
    model.addAttribute("vistaActual", "incentivos");
    return "personaDonante/incentivos";
  }
  @GetMapping("/mapaDonaciones")
  public String mapaDonaciones(Model model) {
    model.addAttribute("titulo", "Mapa donaciones");
    model.addAttribute("vistaActual", "mapaDonaciones");
    return "personaDonante/mapaDonaciones";
  }
  @GetMapping("/verNecesidadEntidad")
  public String verNecesidadEntidad(Model model) {
    model.addAttribute("titulo", "Ver necesidad entidad");
    model.addAttribute("vistaActual", "verNecesidadEntidad");
    return "personaDonante/verNecesidadEntidad";
  }
  @GetMapping("/notificaciones")
  public String notificaciones(HttpSession session, Model model) {
    model.addAttribute("titulo", "Mis notificaciones");
    model.addAttribute("vistaActual", "notificaciones");

    Long idUsuarioAuth = (Long) session.getAttribute("idUsuarioAuth");
    List<NotificacionDto> notificaciones = notificacionesApiService.obtenerMisNotificaciones(idUsuarioAuth);
    model.addAttribute("notificaciones", notificaciones);

    return "personaDonante/notificaciones";
  }
}
