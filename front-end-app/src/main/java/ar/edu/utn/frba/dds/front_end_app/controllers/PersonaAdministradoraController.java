package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/personaAdministradora")
@Controller
public class PersonaAdministradoraController {
  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/gestionDeDonantes")
  public String gestionDeDonantes(Model model) {
    model.addAttribute("titulo", "Gestión de donantes");
    model.addAttribute("vistaActual", "gestionDeDonantes");
    return "personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/registroDeDonaciones")
  public String registroDeDonaciones(Model model) {
    model.addAttribute("titulo", "Registro de donaciones");
    model.addAttribute("vistaActual", "registroDeDonaciones");
    return "personaAdministradora/registroDeDonaciones";
  }

  @GetMapping("/asignacionDeDonaciones")
  public String asignacionDeDonaciones(Model model) {
    model.addAttribute("titulo", "Asignación de donaciones");
    model.addAttribute("vistaActual", "asignacionDeDonaciones");
    return "personaAdministradora/asignacionDeDonaciones";
  }

  @GetMapping("/camiones")
  public String camiones(Model model) {
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
  }

  @GetMapping("/ranking")
  public String ranking(Model model) {
    model.addAttribute("titulo", "Ranking");
    model.addAttribute("vistaActual", "ranking");
    return "personaAdministradora/ranking";
  }

  @GetMapping("/registrarDonante")
  public String registrarDonante(Model model) {
    model.addAttribute("titulo", "Registrar donante");
    model.addAttribute("vistaActual", "registrarDonante");
    return "personaAdministradora/registrarDonante";
  }

  @GetMapping("/registrarRepresentante")
  public String registrarRepresentante(Model model) {
    model.addAttribute("titulo", "Registrar representante");
    model.addAttribute("vistaActual", "registrarRepresentante");
    return "personaAdministradora/registrarRepresentante";
  }
}
