package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.AccesoServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AccesoController {

  private final AccesoServiceImpl accesoServiceImpl;

  public AccesoController(AccesoServiceImpl accesoServiceImpl) {
    this.accesoServiceImpl = accesoServiceImpl;
  }

  @GetMapping({"/", "/acceso/main"})
  public String home(Model model) {
    List<DonanteDto> donantes;
    boolean errorCarga = false;
    try {
      donantes = accesoServiceImpl.getAll();
    } catch (BackendNoDisponibleException e) {
      donantes = List.of();
      errorCarga = true;
    }
    model.addAttribute("titulo", "Página principal");
    model.addAttribute("vistaActual", "inicio");
    model.addAttribute("cantidadDonantes", donantes.size());
    model.addAttribute("donantes", donantes);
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

  @GetMapping("/registro")
  public String registro(Model model) {
    model.addAttribute("titulo", "Registro");
    return "acceso/registro";
  }
}
