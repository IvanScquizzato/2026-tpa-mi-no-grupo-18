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
    return "redirect:/personaAdministradora/registrarDonante";
  }
  @GetMapping("/registrarDonante")
  public String registrarDonante(Model model) {
    model.addAttribute("titulo", "Registrar donante");
    model.addAttribute("vistaActual", "registrarDonante");
    return "personaAdministradora/registrarDonante";
  }
  @GetMapping("/registrarDonacion")
  public String registrarDonacion(Model model) {
    model.addAttribute("titulo", "Registrar donación");
    model.addAttribute("vistaActual", "registrarDonacion");
    return "personaAdministradora/registrarDonacion";
  }
  @GetMapping("/ranking")
  public String ranking(Model model) {
    model.addAttribute("titulo", "Ranking");
    model.addAttribute("vistaActual", "ranking");
    return "personaAdministradora/ranking";
  }
  @GetMapping("/camiones")
  public String camiones(Model model) {
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
  }
}
