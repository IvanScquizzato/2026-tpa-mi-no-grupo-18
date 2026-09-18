package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesoController {
  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("titulo", "Pagina principal");
    model.addAttribute("vistaActual", "inicio");
    return "acceso/main";
  }
  @GetMapping("/quienesSomos")
  public String quienesSomos(Model model) {
    model.addAttribute("titulo", "Quienes somos");
    model.addAttribute("vistaActual", "quienesSomos");
    return "acceso/quienesSomos";
  }
  @GetMapping("/empresas")
  public String empresas(Model model) {
    model.addAttribute("titulo", "Empresas");
    model.addAttribute("vistaActual", "empresas");
    return "acceso/empresas";
  }
  @GetMapping("/programas")
  public String programas(Model model) {
    model.addAttribute("titulo", "Programas");
    model.addAttribute("vistaActual", "programas");
    return "acceso/programas";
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
