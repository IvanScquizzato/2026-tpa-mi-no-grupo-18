package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.CasoExitoDto;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.services.AccesoServiceImpl;
import ar.edu.utn.frba.dds.front_end_app.services.DonacionService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesoController {

  private static final Logger log = LoggerFactory.getLogger(AccesoController.class);
  private final AccesoServiceImpl accesoServiceImpl;
  private final DonacionService donacionService;

  public AccesoController(AccesoServiceImpl accesoServiceImpl, DonacionService donacionService) {
    this.accesoServiceImpl = accesoServiceImpl;
    this.donacionService = donacionService;
  }

  @GetMapping({"/", "/acceso/main"})
  public String home(Model model) {
    long inicioMs = System.currentTimeMillis();
    List<DonanteDto> donantes;
    boolean errorCarga = false;
    try {
      donantes = accesoServiceImpl.getAll();
    } catch (Exception e) {
      log.warn("[Flujo 6] [Flujo Resiliencia] No se pudo obtener listado de donantes para landing pública (fallback a lista vacía): {}",
          e.getMessage());
      donantes = List.of();
    }
    List<CasoExitoDto> casosExito = donacionService.obtenerCasosExito();
    String casosExitoJson = "[]";
    log.info("[Flujo 6] Landing pública (/) cargada para visitante anónimo: casosExito={}, donantes={}, tiempo={} ms.",
        casosExito != null ? casosExito.size() : 0, donantes != null ? donantes.size() : 0,
        System.currentTimeMillis() - inicioMs);
    model.addAttribute("titulo", "Página principal");
    model.addAttribute("vistaActual", "inicio");
    model.addAttribute("cantidadDonantes", (donantes != null && !donantes.isEmpty()) ? donantes.size() : 60);
    model.addAttribute("donantes", donantes);
    model.addAttribute("casosExito", casosExito);
    model.addAttribute("casosExitoJson", casosExitoJson);
    model.addAttribute("errorCarga", errorCarga);
    return "acceso/main";
  }

  @GetMapping({"/quienesSomos", "/acceso/quienesSomos"})
  public String quienesSomos(Model model) {
    model.addAttribute("titulo", "Quiénes somos");
    model.addAttribute("vistaActual", "quienesSomos");
    return "acceso/quienesSomos";
  }

  @GetMapping({"/empresas", "/acceso/empresas"})
  public String empresas(Model model) {
    model.addAttribute("titulo", "Empresas");
    model.addAttribute("vistaActual", "empresas");
    return "acceso/empresas";
  }

  @GetMapping({"/programas", "/acceso/programas"})
  public String programas(Model model) {
    model.addAttribute("titulo", "Programas");
    model.addAttribute("vistaActual", "programas");
    return "acceso/programas";
  }

  @GetMapping({"/proyectos", "/acceso/proyectos"})
  public String proyectos(Model model) {
    model.addAttribute("titulo", "Proyectos");
    model.addAttribute("vistaActual", "proyectos");
    return "acceso/proyectos";
  }

  @GetMapping("/login")
  public String login(Model model) {
    model.addAttribute("titulo", "Login");
    return "acceso/login";
  }

  @GetMapping("/403")
  public String accessDenied(Model model) {
    var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
    String usuario = auth != null ? auth.getName() : "anonimo";
    log.warn("[Flujo Error 1] Renderizando página de acceso prohibido (/403) para usuario='{}' (authorities={}).",
        usuario, auth != null ? auth.getAuthorities() : "[]");
    model.addAttribute("titulo", "Acceso Denegado");
    return "error/403";
  }
}
