package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.*;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.AccesoServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class AccesoController {

  private static final Logger log = LoggerFactory.getLogger(AccesoController.class);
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
    model.addAttribute("cantidadDonantes", donantes != null ? donantes.size() : 0);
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

  @PostMapping("/registro")
  public String procesarRegistro(@ModelAttribute RegistroDonanteForm form, Model model) {
    model.addAttribute("titulo", "Registro");
    try {
      accesoServiceImpl.registrarDonante(form);
      return "redirect:/login?registroExitoso";
    } catch (IllegalArgumentException e) {
      model.addAttribute("error", e.getMessage());
      return "acceso/registro";
    } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
      log.error("Error al registrar donante en servicio externo: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
      if (e.getStatusCode().value() == 409) {
        model.addAttribute("error", "El nombre de usuario ya se encuentra registrado.");
      } else {
        model.addAttribute("error", "Ocurrió un error en el servicio de registro. Intente nuevamente.");
      }
      return "acceso/registro";
    } catch (Exception e) {
      log.error("Error al registrar donante: {}", e.getMessage());
      model.addAttribute("error", "Ocurrió un error al procesar el registro: " + e.getMessage());
      return "acceso/registro";
    }
  }

  @GetMapping("/403")
  public String accessDenied(Model model) {
    model.addAttribute("titulo", "Acceso Denegado");
    return "error/403";
  }
}
