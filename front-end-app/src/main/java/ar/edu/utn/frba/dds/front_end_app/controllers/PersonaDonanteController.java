package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/personaDonante")
@Controller
public class PersonaDonanteController {
  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaDonante/misDonaciones";
  }

  @GetMapping("/misDonaciones")
  public String misDonaciones(Model model) {
    model.addAttribute("titulo", "Mis donaciones");
    model.addAttribute("vistaActual", "misDonaciones");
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
}
